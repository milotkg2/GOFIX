import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ChatbotContext, ChatbotRequest, ChatbotResponse } from '../models/chatbot.model';
import { ApiService } from './api.service';

@Injectable({
  providedIn: 'root',
})
export class ChatbotService {
  constructor(private readonly apiService: ApiService) {}

  sendMessage(message: string, context?: ChatbotContext | null): Observable<ChatbotResponse> {
    const payload: ChatbotRequest = { message, context: context ?? null };
    return this.apiService.post<ChatbotResponse>('/chatbot/message', payload);
  }
}
