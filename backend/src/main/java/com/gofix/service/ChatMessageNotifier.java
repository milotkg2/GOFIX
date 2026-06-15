package com.gofix.service;

import com.gofix.dto.ChatMessageResponse;
import com.gofix.model.Reservation;
import com.gofix.model.enums.Role;
import com.gofix.repository.ReservationRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class ChatMessageNotifier {

    static final String ADMIN_NOTIFICATIONS_TOPIC = "/topic/chat.admin.notifications";

    private final SimpMessagingTemplate messagingTemplate;
    private final ReservationRepository reservationRepository;

    public ChatMessageNotifier(
            SimpMessagingTemplate messagingTemplate,
            ReservationRepository reservationRepository
    ) {
        this.messagingTemplate = messagingTemplate;
        this.reservationRepository = reservationRepository;
    }

    public void broadcast(ChatMessageResponse response) {
        messagingTemplate.convertAndSend("/topic/chat." + response.reservationId(), response);

        Reservation reservation = reservationRepository.findById(response.reservationId())
                .orElse(null);
        if (reservation == null) {
            return;
        }

        if (response.senderRole() == Role.CLIENTE) {
            messagingTemplate.convertAndSend(ADMIN_NOTIFICATIONS_TOPIC, response);
        } else {
            messagingTemplate.convertAndSend(clientNotificationsTopic(reservation.getUser().getId()), response);
        }
    }

    static String clientNotificationsTopic(Long userId) {
        return "/topic/chat.client." + userId;
    }
}
