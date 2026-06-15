import { ReservationStatus } from '../models/reservation.model';

/** Flujo principal de reparación (RF-08). */
export const REPAIR_FLOW_STATUSES: ReservationStatus[] = [
  'PENDIENTE',
  'RECEPCIONADO',
  'EN_DIAGNOSTICO',
  'ESPERANDO_REPUESTOS',
  'EN_REPARACION',
  'LISTO_PARA_RETIRO',
  'ENTREGADO',
];

export type TimelineStepState = 'completed' | 'current' | 'pending' | 'skipped' | 'rejected';

export interface TimelineStep {
  status: ReservationStatus;
  state: TimelineStepState;
  changedAt?: string;
  note?: string | null;
}

export function buildTimelineSteps(
  currentStatus: ReservationStatus,
  history: { status: ReservationStatus; changedAt: string; note?: string | null }[]
): TimelineStep[] {
  if (currentStatus === 'RECHAZADA') {
    return [
      {
        status: 'PENDIENTE',
        state: history.some((h) => h.status === 'PENDIENTE') ? 'completed' : 'current',
        changedAt: history.find((h) => h.status === 'PENDIENTE')?.changedAt,
      },
      {
        status: 'RECHAZADA',
        state: 'rejected',
        changedAt: history.find((h) => h.status === 'RECHAZADA')?.changedAt,
        note: history.find((h) => h.status === 'RECHAZADA')?.note,
      },
    ];
  }

  const visitedStatuses = new Set(history.map((h) => h.status));
  const skippedOptional =
    currentStatus !== 'ESPERANDO_REPUESTOS' &&
    !visitedStatuses.has('ESPERANDO_REPUESTOS') &&
    isPastStatus(currentStatus, 'ESPERANDO_REPUESTOS');

  const flow = REPAIR_FLOW_STATUSES.filter(
    (status) => status !== 'ESPERANDO_REPUESTOS' || !skippedOptional
  );

  const currentIndex = flow.indexOf(currentStatus);

  return flow.map((status, index) => {
    const entry = history.find((h) => h.status === status);
    let state: TimelineStepState;

    if (index < currentIndex) {
      state = 'completed';
    } else if (index === currentIndex) {
      state = currentStatus === 'ENTREGADO' ? 'completed' : 'current';
    } else {
      state = 'pending';
    }

    return {
      status,
      state,
      changedAt: entry?.changedAt,
      note: entry?.note,
    };
  });
}

function isPastStatus(current: ReservationStatus, target: ReservationStatus): boolean {
  const currentIndex = REPAIR_FLOW_STATUSES.indexOf(current);
  const targetIndex = REPAIR_FLOW_STATUSES.indexOf(target);
  return currentIndex > targetIndex;
}
