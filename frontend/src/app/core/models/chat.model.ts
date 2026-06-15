export type ChatSenderRole = 'CLIENTE' | 'ADMIN';

export interface ChatMessage {
  id: number;
  reservationId: number;
  senderId: number;
  senderName: string;
  senderRole: ChatSenderRole;
  content: string;
  sentAt: string;
}

export interface SendChatMessagePayload {
  reservationId: number;
  content: string;
}
