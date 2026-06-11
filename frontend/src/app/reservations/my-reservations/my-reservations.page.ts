import { Component, OnInit } from '@angular/core';
import { ReservationService } from '../../core/services/reservation.service';
import { Reservation } from '../../core/models/reservation.model';
import { getReservationStatusLabel } from '../../core/utils/reservation-status.util';

@Component({
  selector: 'app-my-reservations',
  templateUrl: './my-reservations.page.html',
  styleUrls: ['./my-reservations.page.scss'],
  standalone: false,
})
export class MyReservationsPage implements OnInit {
  reservations: Reservation[] = [];
  loading = false;
  errorMessage = '';

  constructor(private readonly reservationService: ReservationService) {}

  ngOnInit(): void {
    this.loadReservations();
  }

  loadReservations(): void {
    this.loading = true;
    this.reservationService.getMyReservations().subscribe({
      next: (reservations) => {
        this.reservations = reservations;
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'No fue posible cargar tus reservas.';
        this.loading = false;
      },
    });
  }

  statusLabel(status: Reservation['status']): string {
    return getReservationStatusLabel(status);
  }

  formatDateTime(date: string, time: string): string {
    return `${date} ${time.slice(0, 5)}`;
  }
}
