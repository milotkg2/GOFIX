package com.gofix.controller;

import com.gofix.dto.ChatMessageResponse;
import com.gofix.dto.SendChatMessageRequest;
import com.gofix.service.ChatMessageNotifier;
import com.gofix.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
public class ChatWebSocketController {

    private final ChatService chatService;
    private final ChatMessageNotifier chatMessageNotifier;

    public ChatWebSocketController(ChatService chatService, ChatMessageNotifier chatMessageNotifier) {
        this.chatService = chatService;
        this.chatMessageNotifier = chatMessageNotifier;
    }

    @MessageMapping("/chat.send")
    public void sendMessage(@Valid @Payload SendChatMessageRequest request, Principal principal) {
        ChatMessageResponse response = chatService.sendMessage(request, principal.getName());
        chatMessageNotifier.broadcast(response);
    }
}
