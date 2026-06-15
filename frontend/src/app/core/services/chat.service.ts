import { Injectable } from '@angular/core';
import { App } from '@capacitor/app';
import { Capacitor } from '@capacitor/core';
import { Client, IMessage, StompSubscription } from '@stomp/stompjs';
import * as SockJS from 'sockjs-client';
import { BehaviorSubject, Observable, Subject } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ChatMessage, SendChatMessagePayload } from '../models/chat.model';
import { ApiService } from './api.service';
import { AuthService } from './auth.service';

@Injectable({
  providedIn: 'root',
})
export class ChatService {
  private client: Client | null = null;
  private inboxSub: StompSubscription | null = null;
  private reservationSub: StompSubscription | null = null;
  private pendingReservationId: number | null = null;
  private connecting = false;
  private appListenerRegistered = false;

  private readonly incomingSubject = new Subject<ChatMessage>();
  private readonly connectedSubject = new BehaviorSubject<boolean>(false);

  constructor(
    private readonly apiService: ApiService,
    private readonly authService: AuthService
  ) {
    this.registerAppLifecycle();
  }

  get incoming$(): Observable<ChatMessage> {
    return this.incomingSubject.asObservable();
  }

  get connected$(): Observable<boolean> {
    return this.connectedSubject.asObservable();
  }

  getHistory(reservationId: number): Observable<ChatMessage[]> {
    return this.apiService.get<ChatMessage[]>(`/chat/reservations/${reservationId}/messages`);
  }

  send(payload: SendChatMessagePayload): Observable<ChatMessage> {
    return this.apiService.post<ChatMessage>(
      `/chat/reservations/${payload.reservationId}/messages`,
      { content: payload.content }
    );
  }

  start(): void {
    if (!this.authService.token) {
      return;
    }

    if (this.client?.active) {
      this.subscribeInbox();
      return;
    }

    if (this.connecting) {
      return;
    }

    if (this.client) {
      this.client.activate();
      return;
    }

    this.connecting = true;
    this.createClient();
  }

  stop(): void {
    this.connecting = false;
    this.pendingReservationId = null;
    this.unsubscribeInbox();
    this.unsubscribeReservation();
    this.connectedSubject.next(false);

    if (this.client) {
      this.client.deactivate();
      this.client = null;
    }
  }

  restart(): void {
    this.stop();
    this.start();
  }

  openReservation(reservationId: number): void {
    this.pendingReservationId = reservationId;
    this.start();

    if (this.client?.connected) {
      this.subscribeReservation(reservationId);
    }
  }

  closeReservation(): void {
    this.pendingReservationId = null;
    this.unsubscribeReservation();
  }

  private registerAppLifecycle(): void {
    if (!Capacitor.isNativePlatform() || this.appListenerRegistered) {
      return;
    }

    this.appListenerRegistered = true;
    void App.addListener('appStateChange', ({ isActive }) => {
      if (isActive && this.authService.token) {
        this.restart();
        if (this.pendingReservationId) {
          this.openReservation(this.pendingReservationId);
        }
      }
    });
  }

  private createClient(): void {
    const token = this.authService.token;
    if (!token) {
      this.connecting = false;
      this.connectedSubject.next(false);
      return;
    }

    const connectHeaders = {
      Authorization: `Bearer ${token}`,
    };

    const clientConfig: ConstructorParameters<typeof Client>[0] = {
      connectHeaders,
      reconnectDelay: 5000,
      heartbeatIncoming: 10000,
      heartbeatOutgoing: 10000,
      onConnect: () => {
        this.connecting = false;
        this.connectedSubject.next(true);
        this.subscribeInbox();
        if (this.pendingReservationId) {
          this.subscribeReservation(this.pendingReservationId);
        }
      },
      onStompError: () => {
        this.connecting = false;
        this.connectedSubject.next(false);
      },
      onWebSocketClose: () => {
        this.connecting = false;
        this.connectedSubject.next(false);
      },
      onDisconnect: () => {
        this.connecting = false;
        this.connectedSubject.next(false);
      },
    };

    if (Capacitor.isNativePlatform()) {
      clientConfig.brokerURL = this.resolveNativeWsUrl();
    } else {
      clientConfig.webSocketFactory = () =>
        new SockJS(this.resolveSockJsUrl()) as unknown as WebSocket;
    }

    this.client = new Client(clientConfig);
    this.client.activate();
  }

  private subscribeInbox(): void {
    this.unsubscribeInbox();
    if (!this.client?.connected) {
      return;
    }

    const destination = this.resolveInboxDestination();
    if (!destination) {
      return;
    }

    this.inboxSub = this.client.subscribe(destination, (message: IMessage) => {
      this.handleIncoming(message);
    });
  }

  private resolveInboxDestination(): string | null {
    if (this.authService.isAdmin) {
      return '/topic/chat.admin.notifications';
    }

    const userId = this.authService.currentUser?.id;
    if (!userId) {
      return null;
    }

    return `/topic/chat.client.${userId}`;
  }

  private subscribeReservation(reservationId: number): void {
    this.unsubscribeReservation();
    if (!this.client?.connected) {
      return;
    }

    this.reservationSub = this.client.subscribe(`/topic/chat.${reservationId}`, (message: IMessage) => {
      this.handleIncoming(message);
    });
  }

  private unsubscribeInbox(): void {
    this.inboxSub?.unsubscribe();
    this.inboxSub = null;
  }

  private unsubscribeReservation(): void {
    this.reservationSub?.unsubscribe();
    this.reservationSub = null;
  }

  private handleIncoming(message: IMessage): void {
    try {
      const payload = JSON.parse(message.body) as ChatMessage;
      this.incomingSubject.next(payload);
    } catch {
      // Ignorar mensajes mal formados
    }
  }

  private resolveApiBaseUrl(): string {
    const apiUrl = environment.apiUrl;
    if (apiUrl.startsWith('/')) {
      return `${window.location.origin}${apiUrl.replace(/\/api\/?$/, '')}`;
    }
    return apiUrl.replace(/\/api\/?$/, '');
  }

  private resolveSockJsUrl(): string {
    const wsUrl = (environment as { wsUrl?: string }).wsUrl;
    if (wsUrl?.startsWith('/')) {
      return `${window.location.origin}${wsUrl}`;
    }
    if (wsUrl) {
      return wsUrl;
    }
    return `${this.resolveApiBaseUrl()}/ws/chat`;
  }

  private resolveNativeWsUrl(): string {
    const apiBase = this.resolveApiBaseUrl();
    return `${apiBase.replace(/^http/i, 'ws')}/ws/chat-native`;
  }
}
