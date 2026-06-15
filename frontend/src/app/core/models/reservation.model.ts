export type ReservationStatus =
  | 'PENDIENTE'
  | 'RECEPCIONADO'
  | 'EN_DIAGNOSTICO'
  | 'ESPERANDO_REPUESTOS'
  | 'EN_REPARACION'
  | 'LISTO_PARA_RETIRO'
  | 'ENTREGADO'
  | 'RECHAZADA';

export interface Reservation {
  id: number;
  orderNumber: string;
  serviceId: number;
  serviceName: string;
  userId: number;
  userFullName: string;
  userEmail: string;
  scheduledDate: string;
  scheduledTime: string;
  deviceModel: string;
  problemDescription: string;
  status: ReservationStatus;
  createdAt: string;
}

export interface StatusHistoryEntry {
  status: ReservationStatus;
  changedAt: string;
  note: string | null;
}

export interface ReservationTracking {
  reservation: Reservation;
  history: StatusHistoryEntry[];
}

export interface CreateReservationPayload {
  serviceId: number;
  scheduledDate: string;
  scheduledTime: string;
  deviceModel: string;
  problemDescription: string;
}

export interface AvailabilityResponse {
  date: string;
  availableSlots: string[];
}
