import { ApiErrorResponse } from '../models/api.model';

const FIELD_LABELS: Record<string, string> = {
  fullName: 'Nombre',
  email: 'Correo',
  phone: 'Teléfono',
  password: 'Contraseña',
  serviceId: 'Servicio',
  scheduledDate: 'Fecha',
  scheduledTime: 'Hora',
  deviceModel: 'Modelo',
  problemDescription: 'Descripción',
};

export function resolveApiError(error: { error?: ApiErrorResponse }, fallback: string): string {
  const body = error.error;
  if (!body) {
    return fallback;
  }

  if (body.code === 'VALIDATION_ERROR' && body.errors && Object.keys(body.errors).length > 0) {
    return Object.entries(body.errors)
      .map(([field, message]) => {
        const label = FIELD_LABELS[field] || field;
        return `${label}: ${message}`;
      })
      .join('. ');
  }

  return body.message || fallback;
}

export function getFormFieldError(
  control: { invalid: boolean; touched: boolean; errors: Record<string, unknown> | null | undefined },
  labels: Record<string, string>,
): string {
  if (!control.touched || !control.errors) {
    return '';
  }

  if (control.errors['required']) {
    return labels['required'] || 'Este campo es obligatorio.';
  }
  if (control.errors['email']) {
    return labels['email'] || 'Ingresa un correo válido.';
  }
  if (control.errors['minlength']) {
    const min = (control.errors['minlength'] as { requiredLength: number }).requiredLength;
    return labels['minlength']?.replace('{min}', String(min))
      || `Debe tener al menos ${min} caracteres.`;
  }
  if (control.errors['pattern']) {
    return labels['pattern'] || 'El formato ingresado no es válido.';
  }

  return '';
}
