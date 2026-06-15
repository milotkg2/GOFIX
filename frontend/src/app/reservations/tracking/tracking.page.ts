import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { ReservationTracking } from '../../core/models/reservation.model';
import { ReservationService } from '../../core/services/reservation.service';
import { getReservationStatusLabel } from '../../core/utils/reservation-status.util';
import { buildTimelineSteps, TimelineStep } from '../../core/utils/repair-timeline.util';

@Component({
  selector: 'app-tracking',
  templateUrl: './tracking.page.html',
  styleUrls: ['./tracking.page.scss'],
  standalone: false,
})
export class TrackingPage implements OnInit {
  tracking: ReservationTracking | null = null;
  timelineSteps: TimelineStep[] = [];
  loading = false;
  errorMessage = '';

  constructor(
    private readonly route: ActivatedRoute,
    private readonly reservationService: ReservationService
  ) {}

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (!id) {
      this.errorMessage = 'Reserva no válida.';
      return;
    }
    this.loadTracking(id);
  }

  loadTracking(id: number): void {
    this.loading = true;
    this.reservationService.getTracking(id).subscribe({
      next: (tracking) => {
        this.tracking = tracking;
        this.timelineSteps = buildTimelineSteps(
          tracking.reservation.status,
          tracking.history
        );
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'No fue posible cargar el seguimiento.';
        this.loading = false;
      },
    });
  }

  statusLabel(status: TimelineStep['status']): string {
    return getReservationStatusLabel(status);
  }

  formatDateTime(value?: string): string {
    if (!value) {
      return '';
    }
    const date = new Date(value);
    return date.toLocaleString('es-CL', {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  }

  formatSchedule(date: string, time: string): string {
    return `${date} ${time.slice(0, 5)}`;
  }
}
