import { ReservationStatus } from '../models/reservation.model';

const STATUS_LABELS: Record<ReservationStatus, string> = {
  PENDIENTE: 'Pendiente',
  RECEPCIONADO: 'Recepcionado',
  EN_DIAGNOSTICO: 'En diagnóstico',
  ESPERANDO_REPUESTOS: 'Esperando repuestos',
  EN_REPARACION: 'En reparación',
  LISTO_PARA_RETIRO: 'Listo para retiro',
  ENTREGADO: 'Entregado',
  RECHAZADA: 'Rechazada',
};

export function getReservationStatusLabel(status: ReservationStatus): string {
  return STATUS_LABELS[status];
}
