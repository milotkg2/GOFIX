import { Component } from '@angular/core';
import { Observable } from 'rxjs';
import {
  ChatNotificationService,
  ChatNotificationView,
} from '../../core/services/chat-notification.service';

@Component({
  selector: 'app-chat-notification-banner',
  templateUrl: './chat-notification-banner.component.html',
  styleUrls: ['./chat-notification-banner.component.scss'],
  standalone: false,
})
export class ChatNotificationBannerComponent {
  readonly notification$: Observable<ChatNotificationView | null>;

  constructor(private readonly chatNotifications: ChatNotificationService) {
    this.notification$ = this.chatNotifications.notification$;
  }

  open(notification: ChatNotificationView): void {
    this.chatNotifications.openNotification(notification);
  }

  dismiss(): void {
    this.chatNotifications.dismiss();
  }
}
