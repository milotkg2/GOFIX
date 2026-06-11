export interface MessageResponse {
  message: string;
}

export interface ApiErrorResponse {
  status: string;
  message: string;
  code?: string;
  errors?: Record<string, string>;
}
