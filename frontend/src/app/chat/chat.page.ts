import { Component, ElementRef, OnDestroy, OnInit, ViewChild } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { Subscription } from 'rxjs';
import { ChatMessage } from '../core/models/chat.model';
import { AuthService } from '../core/services/auth.service';
import { ChatService } from '../core/services/chat.service';
import { Reservation, ReservationTracking } from '../core/models/reservation.model';
import { ReservationService } from '../core/services/reservation.service';
import { getReservationStatusLabel } from '../core/utils/reservation-status.util';
import { resolveApiError } from '../core/utils/api-error.util';

@Component({
  selector: 'app-chat',
  templateUrl: './chat.page.html',
  styleUrls: ['./chat.page.scss'],
  standalone: false,
})
export class ChatPage implements OnInit, OnDestroy {
  @ViewChild('messagesEnd') messagesEnd?: ElementRef<HTMLDivElement>;

  reservationId = 0;
  reservation: Reservation | null = null;
  messages: ChatMessage[] = [];
  inputMessage = '';
  loading = true;
  errorMessage = '';
  sendErrorMessage = '';
  readOnly = false;
  connected = false;
  sending = false;

  private incomingSub?: Subscription;
  private connectedSub?: Subscription;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly chatService: ChatService,
    private readonly reservationService: ReservationService,
    private readonly authService: AuthService
  ) {}

  ngOnInit(): void {
    this.reservationId = Number(this.route.snapshot.paramMap.get('reservationId'));
    if (!this.reservationId) {
      this.errorMessage = 'Reserva no válida.';
      this.loading = false;
      return;
    }

    this.incomingSub = this.chatService.incoming$.subscribe((message: ChatMessage) => {
      if (message.reservationId === this.reservationId && !this.hasMessage(message)) {
        this.messages = [...this.messages, message];
        this.scrollToBottom();
      }
    });

    this.connectedSub = this.chatService.connected$.subscribe((connected) => {
      this.connected = connected;
    });

    this.loadChat();
  }

  ngOnDestroy(): void {
    this.incomingSub?.unsubscribe();
    this.connectedSub?.unsubscribe();
    this.chatService.closeReservation();
  }

  loadChat(): void {
    this.loading = true;
    this.reservationService.getTracking(this.reservationId).subscribe({
      next: (tracking: ReservationTracking) => {
        this.reservation = tracking.reservation;
        this.readOnly =
          tracking.reservation.status === 'ENTREGADO' ||
          tracking.reservation.status === 'RECHAZADA';
        this.loadMessages();
      },
      error: () => {
        this.errorMessage = 'No fue posible cargar la conversación.';
        this.loading = false;
      },
    });
  }

  loadMessages(): void {
    this.chatService.getHistory(this.reservationId).subscribe({
      next: (messages: ChatMessage[]) => {
        this.messages = messages;
        this.loading = false;
        this.scrollToBottom();

        if (!this.readOnly) {
          this.chatService.openReservation(this.reservationId);
        }
      },
      error: () => {
        this.errorMessage = 'No fue posible cargar el historial del chat.';
        this.loading = false;
      },
    });
  }

  sendMessage(): void {
    const content = this.inputMessage.trim();
    if (!content || this.readOnly || this.sending) {
      return;
    }

    this.sending = true;
    this.sendErrorMessage = '';

    this.chatService.send({ reservationId: this.reservationId, content }).subscribe({
      next: (message) => {
        this.sending = false;
        this.inputMessage = '';
        if (!this.hasMessage(message)) {
          this.messages = [...this.messages, message];
          this.scrollToBottom();
        }
      },
      error: (error) => {
        this.sending = false;
        this.sendErrorMessage = resolveApiError(error, 'No se pudo enviar el mensaje.');
      },
    });
  }

  isOwnMessage(message: ChatMessage): boolean {
    return message.senderId === this.authService.currentUser?.id;
  }

  isTechnician(message: ChatMessage): boolean {
    return message.senderRole === 'ADMIN';
  }

  statusLabel(status: Reservation['status']): string {
    return getReservationStatusLabel(status);
  }

  get backUrl(): string {
    return this.authService.isAdmin ? '/admin/reservations' : '/reservations/my';
  }

  formatTime(value: string): string {
    return new Date(value).toLocaleString('es-CL', {
      day: '2-digit',
      month: 'short',
      hour: '2-digit',
      minute: '2-digit',
    });
  }

  private hasMessage(message: ChatMessage): boolean {
    return this.messages.some((existing) => existing.id === message.id);
  }

  private scrollToBottom(): void {
    setTimeout(() => {
      const container = this.messagesEnd?.nativeElement;
      if (container) {
        container.scrollIntoView({ behavior: 'smooth', block: 'end' });
      }
    });
  }
}
