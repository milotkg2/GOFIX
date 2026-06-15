import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import {
  AvailabilityResponse,
  CreateReservationPayload,
  Reservation,
  ReservationStatus,
  ReservationTracking,
} from '../models/reservation.model';
import { ApiService } from './api.service';

@Injectable({
  providedIn: 'root',
})
export class ReservationService {
  constructor(private readonly apiService: ApiService) {}

  getAvailability(date: string): Observable<AvailabilityResponse> {
    return this.apiService.get<AvailabilityResponse>(`/reservations/availability?date=${date}`);
  }

  create(payload: CreateReservationPayload): Observable<Reservation> {
    return this.apiService.post<Reservation>('/reservations', payload);
  }

  getMyReservations(): Observable<Reservation[]> {
    return this.apiService.get<Reservation[]>('/reservations/my');
  }

  getTracking(id: number): Observable<ReservationTracking> {
    return this.apiService.get<ReservationTracking>(`/reservations/${id}/tracking`);
  }

  getTrackingByOrderNumber(orderNumber: string): Observable<ReservationTracking> {
    return this.apiService.get<ReservationTracking>(
      `/reservations/tracking?orderNumber=${encodeURIComponent(orderNumber)}`
    );
  }

  getAdminReservations(params: {
    status?: ReservationStatus;
    search?: string;
  }): Observable<Reservation[]> {
    const query = new URLSearchParams();
    if (params.status) query.set('status', params.status);
    if (params.search) query.set('search', params.search);
    const suffix = query.toString() ? `?${query.toString()}` : '';
    return this.apiService.get<Reservation[]>(`/admin/reservations${suffix}`);
  }

  accept(id: number): Observable<Reservation> {
    return this.apiService.put<Reservation>(`/admin/reservations/${id}/accept`, {});
  }

  reject(id: number): Observable<Reservation> {
    return this.apiService.put<Reservation>(`/admin/reservations/${id}/reject`, {});
  }

  updateStatus(id: number, status: ReservationStatus): Observable<Reservation> {
    return this.apiService.put<Reservation>(`/admin/reservations/${id}/status`, { status });
  }
}
