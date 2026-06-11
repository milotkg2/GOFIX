import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ServiceItem, ServicePayload } from '../models/service.model';
import { ApiService } from './api.service';
import { MessageResponse } from '../models/api.model';

@Injectable({
  providedIn: 'root',
})
export class CatalogService {
  constructor(private readonly apiService: ApiService) {}

  getPublicCatalog(): Observable<ServiceItem[]> {
    return this.apiService.get<ServiceItem[]>('/services');
  }

  getPublicService(id: number): Observable<ServiceItem> {
    return this.apiService.get<ServiceItem>(`/services/${id}`);
  }

  getAdminCatalog(): Observable<ServiceItem[]> {
    return this.apiService.get<ServiceItem[]>('/admin/services');
  }

  createService(payload: ServicePayload): Observable<ServiceItem> {
    return this.apiService.post<ServiceItem>('/admin/services', payload);
  }

  updateService(id: number, payload: ServicePayload): Observable<ServiceItem> {
    return this.apiService.put<ServiceItem>(`/admin/services/${id}`, payload);
  }

  deactivateService(id: number): Observable<MessageResponse> {
    return this.apiService.delete<MessageResponse>(`/admin/services/${id}`);
  }
}
