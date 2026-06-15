import { Component, OnDestroy, OnInit } from '@angular/core';
import { Subject, Subscription } from 'rxjs';
import { debounceTime, distinctUntilChanged } from 'rxjs/operators';
import { ReservationService } from '../../core/services/reservation.service';
import { Reservation, ReservationStatus } from '../../core/models/reservation.model';
import { getReservationStatusLabel } from '../../core/utils/reservation-status.util';

interface StatusFilterOption {
  value: ReservationStatus | null;
  label: string;
}

@Component({
  selector: 'app-reservations-admin',
  templateUrl: './reservations-admin.page.html',
  styleUrls: ['./reservations-admin.page.scss'],
  standalone: false,
})
export class ReservationsAdminPage implements OnInit, OnDestroy {
  reservations: Reservation[] = [];
  loading = false;
  errorMessage = '';
  successMessage = '';

  filterStatus: ReservationStatus | null = null;
  searchQuery = '';

  readonly statusFilters: StatusFilterOption[] = [
    { value: null, label: 'Todos' },
    { value: 'PENDIENTE', label: 'Pendiente' },
    { value: 'RECEPCIONADO', label: 'Recepcionado' },
    { value: 'EN_DIAGNOSTICO', label: 'En diagnóstico' },
    { value: 'ESPERANDO_REPUESTOS', label: 'Esperando repuestos' },
    { value: 'EN_REPARACION', label: 'En reparación' },
    { value: 'LISTO_PARA_RETIRO', label: 'Listo para retiro' },
    { value: 'ENTREGADO', label: 'Entregado' },
    { value: 'RECHAZADA', label: 'Rechazada' },
  ];

  readonly statusOptions: ReservationStatus[] = [
    'RECEPCIONADO',
    'EN_DIAGNOSTICO',
    'ESPERANDO_REPUESTOS',
    'EN_REPARACION',
    'LISTO_PARA_RETIRO',
    'ENTREGADO',
  ];

  private readonly searchSubject = new Subject<string>();
  private searchSub?: Subscription;

  constructor(private readonly reservationService: ReservationService) {}

  ngOnInit(): void {
    this.searchSub = this.searchSubject
      .pipe(debounceTime(350), distinctUntilChanged())
      .subscribe(() => this.loadReservations());

    this.loadReservations();
  }

  ngOnDestroy(): void {
    this.searchSub?.unsubscribe();
  }

  setStatusFilter(status: ReservationStatus | null): void {
    this.filterStatus = status;
    this.loadReservations();
  }

  onSearchInput(value: string): void {
    this.searchQuery = value;
    this.searchSubject.next(value.trim());
  }

  clearSearch(): void {
    this.searchQuery = '';
    this.searchSubject.next('');
  }

  loadReservations(): void {
    this.loading = true;
    this.errorMessage = '';

    this.reservationService.getAdminReservations({
      status: this.filterStatus ?? undefined,
      search: this.searchQuery.trim() || undefined,
    }).subscribe({
      next: (reservations) => {
        this.reservations = reservations;
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'No fue posible cargar las reservas.';
        this.loading = false;
      },
    });
  }

  accept(reservation: Reservation): void {
    this.reservationService.accept(reservation.id).subscribe({
      next: () => {
        this.successMessage = `Reserva ${reservation.orderNumber} aceptada.`;
        this.loadReservations();
      },
      error: () => {
        this.errorMessage = 'No fue posible aceptar la reserva.';
      },
    });
  }

  reject(reservation: Reservation): void {
    this.reservationService.reject(reservation.id).subscribe({
      next: () => {
        this.successMessage = `Reserva ${reservation.orderNumber} rechazada.`;
        this.loadReservations();
      },
      error: () => {
        this.errorMessage = 'No fue posible rechazar la reserva.';
      },
    });
  }

  updateStatus(reservation: Reservation, status: ReservationStatus): void {
    this.reservationService.updateStatus(reservation.id, status).subscribe({
      next: () => {
        this.successMessage = `Estado actualizado para ${reservation.orderNumber}.`;
        this.loadReservations();
      },
      error: (error) => {
        this.errorMessage = error.error?.message || 'No fue posible actualizar el estado.';
      },
    });
  }

  statusLabel(status: ReservationStatus): string {
    return getReservationStatusLabel(status);
  }
}
