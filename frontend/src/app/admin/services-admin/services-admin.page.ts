import { Component, OnInit } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { CatalogService } from '../../core/services/catalog.service';
import { ServiceItem } from '../../core/models/service.model';

@Component({
  selector: 'app-services-admin',
  templateUrl: './services-admin.page.html',
  styleUrls: ['./services-admin.page.scss'],
  standalone: false,
})
export class ServicesAdminPage implements OnInit {
  services: ServiceItem[] = [];
  loading = false;
  saving = false;
  errorMessage = '';
  successMessage = '';
  editingId: number | null = null;
  showForm = false;

  form = this.formBuilder.group({
    name: ['', [Validators.required, Validators.minLength(2)]],
    description: ['', [Validators.required, Validators.minLength(5)]],
    price: [null as number | null, [Validators.required, Validators.min(1)]],
    imageUrl: [''],
    active: [true],
  });

  constructor(
    private readonly formBuilder: FormBuilder,
    private readonly catalogService: CatalogService,
  ) {}

  ngOnInit(): void {
    this.loadServices();
  }

  loadServices(): void {
    this.loading = true;
    this.catalogService.getAdminCatalog().subscribe({
      next: (services) => {
        this.services = services;
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'No fue posible cargar los servicios.';
        this.loading = false;
      },
    });
  }

  openCreateForm(): void {
    this.editingId = null;
    this.showForm = true;
    this.form.reset({ name: '', description: '', price: null, imageUrl: '', active: true });
  }

  openEditForm(service: ServiceItem): void {
    this.editingId = service.id;
    this.showForm = true;
    this.form.patchValue({
      name: service.name,
      description: service.description,
      price: service.price,
      imageUrl: service.imageUrl || '',
      active: service.active,
    });
  }

  cancelForm(): void {
    this.showForm = false;
    this.editingId = null;
    this.form.reset();
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.saving = true;
    this.errorMessage = '';
    this.successMessage = '';

    const payload = {
      name: this.form.value.name!,
      description: this.form.value.description!,
      price: Number(this.form.value.price),
      imageUrl: this.form.value.imageUrl || null,
      active: this.form.value.active ?? true,
    };

    const request = this.editingId
      ? this.catalogService.updateService(this.editingId, payload)
      : this.catalogService.createService(payload);

    request.subscribe({
      next: () => {
        this.saving = false;
        this.successMessage = this.editingId ? 'Servicio actualizado.' : 'Servicio creado.';
        this.cancelForm();
        this.loadServices();
      },
      error: (error) => {
        this.saving = false;
        this.errorMessage = error.error?.message || 'No fue posible guardar el servicio.';
      },
    });
  }

  deactivate(service: ServiceItem): void {
    if (!confirm(`¿Deshabilitar el servicio "${service.name}"?`)) {
      return;
    }

    this.catalogService.deactivateService(service.id).subscribe({
      next: () => {
        this.successMessage = 'Servicio deshabilitado.';
        this.loadServices();
      },
      error: () => {
        this.errorMessage = 'No fue posible deshabilitar el servicio.';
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
}
