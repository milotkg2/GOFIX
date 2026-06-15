import { Component, OnInit } from '@angular/core';
import { NavigationEnd, Router } from '@angular/router';
import { filter } from 'rxjs';
import { AuthService } from './core/services/auth.service';
import { ChatNotificationService } from './core/services/chat-notification.service';

@Component({
  selector: 'app-root',
  templateUrl: 'app.component.html',
  styleUrls: ['app.component.scss'],
  standalone: false,
})
export class AppComponent implements OnInit {
  constructor(
    private readonly authService: AuthService,
    private readonly chatNotifications: ChatNotificationService,
    private readonly router: Router
  ) {}

  ngOnInit(): void {
    this.syncChatNotifications();

    this.router.events
      .pipe(filter((event): event is NavigationEnd => event instanceof NavigationEnd))
      .subscribe(() => this.syncChatNotifications());
  }

  private syncChatNotifications(): void {
    if (this.authService.isAuthenticated) {
      this.chatNotifications.start();
    } else {
      this.chatNotifications.stop();
    }
  }
}
