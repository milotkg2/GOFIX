import { Component, OnInit } from '@angular/core';
import { ReservationService } from '../../core/services/reservation.service';
import { Reservation, ReservationStatus } from '../../core/models/reservation.model';
import { getReservationStatusLabel } from '../../core/utils/reservation-status.util';

@Component({
  selector: 'app-reservations-admin',
  templateUrl: './reservations-admin.page.html',
  styleUrls: ['./reservations-admin.page.scss'],
  standalone: false,
})
export class ReservationsAdminPage implements OnInit {
  reservations: Reservation[] = [];
  loading = false;
  errorMessage = '';
  successMessage = '';

  filterStatus = '';
  filterDate = '';
  filterEmail = '';

  readonly statusOptions: ReservationStatus[] = [
    'RECEPCIONADO',
    'EN_DIAGNOSTICO',
    'ESPERANDO_REPUESTOS',
    'EN_REPARACION',
    'LISTO_PARA_RETIRO',
    'ENTREGADO',
  ];

  constructor(private readonly reservationService: ReservationService) {}

  ngOnInit(): void {
    this.loadReservations();
  }

  loadReservations(): void {
    this.loading = true;
    this.errorMessage = '';

    this.reservationService.getAdminReservations({
      status: this.filterStatus as ReservationStatus || undefined,
      date: this.filterDate || undefined,
      clientEmail: this.filterEmail || undefined,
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
