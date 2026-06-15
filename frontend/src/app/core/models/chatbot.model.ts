export interface ChatbotContext {
  pendingIntent?: string | null;
  pendingOrderNumber?: string | null;
}

export interface ChatbotRequest {
  message: string;
  context?: ChatbotContext | null;
}

export interface ChatbotResponse {
  reply: string;
  intent: string;
  suggestions: string[];
  context?: ChatbotContext | null;
}

export interface ChatMessage {
  text: string;
  fromBot: boolean;
  timestamp: Date;
}
