import { Component } from '@angular/core';
import { AuthService } from '../../core/services/auth.service';
import { PlatformService } from '../../core/services/platform.service';
import { BRAND_LOGO } from '../../core/config/brand.config';
import { User } from '../../core/models/user.model';
import { environment } from '../../../environments/environment';

@Component({
  selector: 'app-web-nav',
  templateUrl: './web-nav.component.html',
  styleUrls: ['./web-nav.component.scss'],
  standalone: false,
})
export class WebNavComponent {
  readonly appName = environment.appName;
  readonly brandLogo = BRAND_LOGO;
  menuOpen = false;

  constructor(
    readonly authService: AuthService,
    readonly platform: PlatformService
  ) {}

  get currentUser(): User | null {
    return this.authService.currentUser;
  }

  get isAuthenticated(): boolean {
    return this.authService.isAuthenticated;
  }

  get isAdmin(): boolean {
    return this.authService.isAdmin;
  }

  get isClient(): boolean {
    return this.isAuthenticated && !this.isAdmin;
  }

  toggleMenu(): void {
    this.menuOpen = !this.menuOpen;
  }

  closeMenu(): void {
    this.menuOpen = false;
  }

  logout(): void {
    this.closeMenu();
    this.authService.logout();
  }
}
