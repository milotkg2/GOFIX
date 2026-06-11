import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import {
  AvailabilityResponse,
  CreateReservationPayload,
  Reservation,
  ReservationStatus,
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

  getAdminReservations(params: {
    status?: ReservationStatus;
    date?: string;
    clientEmail?: string;
  }): Observable<Reservation[]> {
    const query = new URLSearchParams();
    if (params.status) query.set('status', params.status);
    if (params.date) query.set('date', params.date);
    if (params.clientEmail) query.set('clientEmail', params.clientEmail);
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
