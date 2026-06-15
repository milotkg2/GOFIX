package com.gofix.dto;

import com.gofix.model.ChatMessage;
import com.gofix.model.enums.Role;

import java.time.LocalDateTime;

public record ChatMessageResponse(
        Long id,
        Long reservationId,
        Long senderId,
        String senderName,
        Role senderRole,
        String content,
        LocalDateTime sentAt
) {
    public static ChatMessageResponse from(ChatMessage message) {
        return new ChatMessageResponse(
                message.getId(),
                message.getReservation().getId(),
                message.getSender().getId(),
                message.getSender().getFullName(),
                message.getSender().getRole(),
                message.getContent(),
                message.getSentAt()
        );
    }
}
