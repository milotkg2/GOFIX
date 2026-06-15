import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { CatalogService } from '../core/services/catalog.service';
import { AuthService } from '../core/services/auth.service';
import { PlatformService } from '../core/services/platform.service';
import { ServiceItem } from '../core/models/service.model';
import { User } from '../core/models/user.model';
import { getServiceImage } from '../core/utils/service-image.util';
import { BRAND_LOGO } from '../core/config/brand.config';
import { environment } from '../../environments/environment';

@Component({
  selector: 'app-home',
  templateUrl: 'home.page.html',
  styleUrls: ['home.page.scss'],
  standalone: false,
})
export class HomePage implements OnInit {
  readonly appName = environment.appName;
  readonly slogan = environment.slogan;
  readonly brandLogo = BRAND_LOGO;

  services: ServiceItem[] = [];
  servicesLoading = false;
  noticeMessage = '';
  currentUser: User | null = null;

  constructor(
    private readonly catalogService: CatalogService,
    private readonly authService: AuthService,
    readonly platform: PlatformService,
    private readonly route: ActivatedRoute
  ) {}

  get isAuthenticated(): boolean {
    return this.authService.isAuthenticated;
  }

  get isAdmin(): boolean {
    return this.authService.isAdmin;
  }

  get isClient(): boolean {
    return this.isAuthenticated && !this.isAdmin;
  }

  ngOnInit(): void {
    this.currentUser = this.authService.currentUser;
    const notice = this.route.snapshot.queryParamMap.get('notice');
    if (notice === 'admin-web-only') {
      this.noticeMessage = 'El panel de administración solo está disponible en la versión web.';
    }

    if (this.platform.isWeb()) {
      this.loadServices();
    }
  }

  logout(): void {
    this.authService.logout();
    this.currentUser = null;
  }

  loadServices(): void {
    this.servicesLoading = true;
    this.catalogService.getPublicCatalog().subscribe({
      next: (services) => {
        this.services = services.slice(0, 4);
        this.servicesLoading = false;
      },
      error: () => {
        this.servicesLoading = false;
      },
    });
  }

  serviceImage(name: string): string {
    return getServiceImage(name);
  }

  formatPrice(price: number): string {
    return new Intl.NumberFormat('es-CL', {
      style: 'currency',
      currency: 'CLP',
      maximumFractionDigits: 0,
    }).format(price);
  }
}
