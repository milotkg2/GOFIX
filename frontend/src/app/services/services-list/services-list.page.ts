import { Component, OnInit } from '@angular/core';
import { CatalogService } from '../../core/services/catalog.service';
import { PlatformService } from '../../core/services/platform.service';
import { ServiceItem } from '../../core/models/service.model';
import { getServiceImage } from '../../core/utils/service-image.util';

@Component({
  selector: 'app-services-list',
  templateUrl: './services-list.page.html',
  styleUrls: ['./services-list.page.scss'],
  standalone: false,
})
export class ServicesListPage implements OnInit {
  services: ServiceItem[] = [];
  loading = false;
  errorMessage = '';

  constructor(
    private readonly catalogService: CatalogService,
    readonly platform: PlatformService
  ) {}

  ngOnInit(): void {
    this.loadServices();
  }

  loadServices(): void {
    this.loading = true;
    this.errorMessage = '';

    this.catalogService.getPublicCatalog().subscribe({
      next: (services) => {
        this.services = services;
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'No fue posible cargar el catálogo de servicios.';
        this.loading = false;
      },
    });
  }

  formatPrice(price: number): string {
    return new Intl.NumberFormat('es-CL', {
      style: 'currency',
      currency: 'CLP',
      maximumFractionDigits: 0,
    }).format(price);
  }

  serviceImage(name: string): string {
    return getServiceImage(name);
  }
}
