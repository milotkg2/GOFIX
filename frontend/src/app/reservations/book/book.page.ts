import { Component, OnInit } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { CatalogService } from '../../core/services/catalog.service';
import { ReservationService } from '../../core/services/reservation.service';
import { ServiceItem } from '../../core/models/service.model';

@Component({
  selector: 'app-book',
  templateUrl: './book.page.html',
  styleUrls: ['./book.page.scss'],
  standalone: false,
})
export class BookPage implements OnInit {
  step = 1;
  services: ServiceItem[] = [];
  availableSlots: string[] = [];
  loadingServices = false;
  loadingSlots = false;
  saving = false;
  errorMessage = '';
  successOrder = '';

  form = this.formBuilder.group({
    serviceId: [null as number | null, Validators.required],
    scheduledDate: ['', Validators.required],
    scheduledTime: ['', Validators.required],
    deviceModel: ['', [Validators.required, Validators.minLength(2)]],
    problemDescription: ['', [Validators.required, Validators.minLength(5)]],
  });

  constructor(
    private readonly formBuilder: FormBuilder,
    private readonly catalogService: CatalogService,
    private readonly reservationService: ReservationService,
    private readonly route: ActivatedRoute,
    private readonly router: Router,
  ) {}

  ngOnInit(): void {
    this.loadServices();
    const serviceId = Number(this.route.snapshot.queryParamMap.get('serviceId'));
    if (serviceId) {
      this.form.patchValue({ serviceId });
    }
  }

  loadServices(): void {
    this.loadingServices = true;
    this.catalogService.getPublicCatalog().subscribe({
      next: (services) => {
        this.services = services;
        this.loadingServices = false;
      },
      error: () => {
        this.errorMessage = 'No fue posible cargar los servicios.';
        this.loadingServices = false;
      },
    });
  }

  nextStep(): void {
    this.errorMessage = '';
    if (this.step === 1 && !this.form.value.serviceId) {
      this.errorMessage = 'Selecciona un servicio.';
      return;
    }
    if (this.step === 2 && !this.form.value.scheduledDate) {
      this.errorMessage = 'Selecciona una fecha.';
      return;
    }
    if (this.step === 3 && !this.form.value.scheduledTime) {
      this.errorMessage = 'Selecciona un horario.';
      return;
    }
    if (this.step === 4 && (this.form.get('deviceModel')?.invalid || this.form.get('problemDescription')?.invalid)) {
      this.form.markAllAsTouched();
      this.errorMessage = 'Completa los datos del equipo.';
      return;
    }
    this.step++;
  }

  prevStep(): void {
    if (this.step > 1) {
      this.step--;
    }
  }

  onDateChange(): void {
    const date = this.form.value.scheduledDate;
    if (!date) {
      this.availableSlots = [];
      return;
    }

    this.loadingSlots = true;
    this.form.patchValue({ scheduledTime: '' });
    this.reservationService.getAvailability(date).subscribe({
      next: (response) => {
        this.availableSlots = response.availableSlots;
        this.loadingSlots = false;
      },
      error: () => {
        this.errorMessage = 'No fue posible cargar los horarios disponibles.';
        this.loadingSlots = false;
      },
    });
  }

  get selectedService(): ServiceItem | undefined {
    return this.services.find((s) => s.id === this.form.value.serviceId);
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.saving = true;
    this.errorMessage = '';

    const { serviceId, scheduledDate, scheduledTime, deviceModel, problemDescription } = this.form.getRawValue();

    this.reservationService.create({
      serviceId: serviceId!,
      scheduledDate: scheduledDate!,
      scheduledTime: this.normalizeTime(scheduledTime!),
      deviceModel: deviceModel!,
      problemDescription: problemDescription!,
    }).subscribe({
      next: (reservation) => {
        this.saving = false;
        this.successOrder = reservation.orderNumber;
        this.step = 5;
      },
      error: (error) => {
        this.saving = false;
        this.errorMessage = error.error?.message || 'No fue posible crear la reserva.';
      },
    });
  }

  goToMyReservations(): void {
    this.router.navigate(['/reservations/my']);
  }

  formatPrice(price: number): string {
    return new Intl.NumberFormat('es-CL', {
      style: 'currency',
      currency: 'CLP',
      maximumFractionDigits: 0,
    }).format(price);
  }

  formatTime(time: string): string {
    return this.normalizeTime(time).slice(0, 5);
  }

  private normalizeTime(time: string): string {
    return time.length === 5 ? `${time}:00` : time;
  }
}
