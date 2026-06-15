import { Component, ElementRef, ViewChild } from '@angular/core';
import { Capacitor } from '@capacitor/core';
import { ChatbotContext, ChatMessage, ChatbotResponse } from '../../core/models/chatbot.model';
import { ChatbotService } from '../../core/services/chatbot.service';

@Component({
  selector: 'app-chatbot-widget',
  templateUrl: './chatbot-widget.component.html',
  styleUrls: ['./chatbot-widget.component.scss'],
  standalone: false,
})
export class ChatbotWidgetComponent {
  @ViewChild('messagesContainer') messagesContainer?: ElementRef<HTMLDivElement>;

  readonly isNative = Capacitor.isNativePlatform();
  isOpen = false;
  loading = false;
  inputMessage = '';
  suggestions: string[] = ['Ver servicios', 'Consultar estado', 'Horarios de atención'];
  messages: ChatMessage[] = [];
  private context: ChatbotContext | null = null;

  constructor(private readonly chatbotService: ChatbotService) {}

  toggleChat(): void {
    this.isOpen = !this.isOpen;
    if (this.isOpen && this.messages.length === 0) {
      this.addBotMessage(
        'Hola, soy el asistente GOFIX. Puedo ayudarte con servicios, horarios y el estado de tu reparación.'
      );
    }
  }

  sendSuggestion(text: string): void {
    this.inputMessage = text;
    this.sendMessage();
  }

  sendMessage(): void {
    const text = this.inputMessage.trim();
    if (!text || this.loading) {
      return;
    }

    this.messages.push({ text, fromBot: false, timestamp: new Date() });
    this.inputMessage = '';
    this.loading = true;
    this.scrollToBottom();

    this.chatbotService.sendMessage(text, this.context).subscribe({
      next: (response: ChatbotResponse) => {
        this.context = response.context ?? null;
        this.suggestions = response.suggestions ?? [];
        this.addBotMessage(response.reply);
        this.loading = false;
      },
      error: () => {
        this.addBotMessage('No pude procesar tu mensaje. Intenta de nuevo en unos segundos.');
        this.loading = false;
      },
    });
  }

  onKeydown(event: KeyboardEvent): void {
    if (event.key === 'Enter' && !event.shiftKey) {
      event.preventDefault();
      this.sendMessage();
    }
  }

  private addBotMessage(text: string): void {
    this.messages.push({ text, fromBot: true, timestamp: new Date() });
    this.scrollToBottom();
  }

  private scrollToBottom(): void {
    setTimeout(() => {
      const container = this.messagesContainer?.nativeElement;
      if (container) {
        container.scrollTop = container.scrollHeight;
      }
    });
  }
}
