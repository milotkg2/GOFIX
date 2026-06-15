import { Injectable, OnDestroy } from '@angular/core';
import { NavigationEnd, Router } from '@angular/router';
import { Capacitor } from '@capacitor/core';
import { Haptics, ImpactStyle } from '@capacitor/haptics';
import { ToastController } from '@ionic/angular';
import { BehaviorSubject, filter, Observable, Subscription } from 'rxjs';
import { ChatMessage } from '../models/chat.model';
import { AuthService } from './auth.service';
import { ChatService } from './chat.service';

export interface ChatNotificationView {
  message: ChatMessage;
  preview: string;
}

@Injectable({
  providedIn: 'root',
})
export class ChatNotificationService implements OnDestroy {
  private activeChatReservationId: number | null = null;
  private incomingSub?: Subscription;
  private routerSub?: Subscription;

  private readonly notificationSubject = new BehaviorSubject<ChatNotificationView | null>(null);

  constructor(
    private readonly chatService: ChatService,
    private readonly authService: AuthService,
    private readonly router: Router,
    private readonly toastController: ToastController
  ) {
    this.routerSub = this.router.events
      .pipe(filter((event): event is NavigationEnd => event instanceof NavigationEnd))
      .subscribe(() => this.syncActiveChatRoute());
  }

  get notification$(): Observable<ChatNotificationView | null> {
    return this.notificationSubject.asObservable();
  }

  ngOnDestroy(): void {
    this.incomingSub?.unsubscribe();
    this.routerSub?.unsubscribe();
  }

  start(): void {
    if (!this.authService.isAuthenticated) {
      return;
    }

    this.syncActiveChatRoute();
    this.chatService.start();

    if (!this.incomingSub) {
      this.incomingSub = this.chatService.incoming$.subscribe((message) => {
        void this.showNotification(message);
      });
    }
  }

  stop(): void {
    this.dismiss();
    this.activeChatReservationId = null;
    this.incomingSub?.unsubscribe();
    this.incomingSub = undefined;
    this.chatService.stop();
  }

  openNotification(notification: ChatNotificationView): void {
    this.dismiss();
    void this.router.navigate(['/chat', notification.message.reservationId]);
  }

  dismiss(): void {
    this.notificationSubject.next(null);
  }

  private syncActiveChatRoute(): void {
    const match = this.router.url.match(/\/chat\/(\d+)/);
    this.activeChatReservationId = match ? Number(match[1]) : null;

    if (this.activeChatReservationId && this.notificationSubject.value?.message.reservationId === this.activeChatReservationId) {
      this.dismiss();
    }
  }

  private async showNotification(message: ChatMessage): Promise<void> {
    const currentUserId = this.authService.currentUser?.id;
    if (!currentUserId || message.senderId === currentUserId) {
      return;
    }

    if (message.reservationId === this.activeChatReservationId) {
      return;
    }

    const preview = message.content.length > 80
      ? `${message.content.slice(0, 80)}...`
      : message.content;

    const notification: ChatNotificationView = { message, preview };

    if (Capacitor.isNativePlatform()) {
      this.notificationSubject.next(notification);
      await this.triggerHaptic();
      return;
    }

    const toast = await this.toastController.create({
      message: `${message.senderName}: ${preview}`,
      duration: 6000,
      position: 'top',
      color: 'secondary',
      cssClass: 'gofix-chat-toast',
      buttons: [
        {
          text: 'Ver chat',
          handler: () => {
            void this.router.navigate(['/chat', message.reservationId]);
          },
        },
      ],
    });

    await toast.present();
  }

  private async triggerHaptic(): Promise<void> {
    try {
      await Haptics.impact({ style: ImpactStyle.Medium });
    } catch {
      // Haptics no disponible en este dispositivo
    }
  }
}
