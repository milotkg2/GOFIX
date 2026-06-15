package com.gofix.controller;

import com.gofix.dto.ChatMessageResponse;
import com.gofix.dto.SendChatMessageContentRequest;
import com.gofix.dto.SendChatMessageRequest;
import com.gofix.service.ChatMessageNotifier;
import com.gofix.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;
    private final ChatMessageNotifier chatMessageNotifier;

    public ChatController(ChatService chatService, ChatMessageNotifier chatMessageNotifier) {
        this.chatService = chatService;
        this.chatMessageNotifier = chatMessageNotifier;
    }

    @GetMapping("/reservations/{reservationId}/messages")
    public ResponseEntity<List<ChatMessageResponse>> getHistory(@PathVariable Long reservationId) {
        return ResponseEntity.ok(chatService.getHistory(reservationId));
    }

    @PostMapping("/reservations/{reservationId}/messages")
    public ResponseEntity<ChatMessageResponse> sendMessage(
            @PathVariable Long reservationId,
            @Valid @RequestBody SendChatMessageContentRequest request
    ) {
        ChatMessageResponse response = chatService.sendMessage(
                new SendChatMessageRequest(reservationId, request.content())
        );
        chatMessageNotifier.broadcast(response);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
