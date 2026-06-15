package com.gofix.controller;

import com.gofix.dto.ChatbotRequest;
import com.gofix.dto.ChatbotResponse;
import com.gofix.service.ChatbotService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chatbot")
public class ChatbotController {

    private final ChatbotService chatbotService;

    public ChatbotController(ChatbotService chatbotService) {
        this.chatbotService = chatbotService;
    }

    @PostMapping("/message")
    public ResponseEntity<ChatbotResponse> message(@Valid @RequestBody ChatbotRequest request) {
        return ResponseEntity.ok(chatbotService.processMessage(request));
    }
}
