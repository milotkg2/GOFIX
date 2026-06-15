package com.gofix.service;

import com.gofix.dto.ChatMessageResponse;
import com.gofix.dto.SendChatMessageRequest;
import com.gofix.exception.BadRequestException;
import com.gofix.exception.ForbiddenException;
import com.gofix.exception.NotFoundException;
import com.gofix.model.ChatMessage;
import com.gofix.model.Reservation;
import com.gofix.model.User;
import com.gofix.model.enums.ReservationStatus;
import com.gofix.model.enums.Role;
import com.gofix.repository.ChatMessageRepository;
import com.gofix.repository.ReservationRepository;
import com.gofix.repository.UserRepository;
import com.gofix.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;

    public ChatService(
            ChatMessageRepository chatMessageRepository,
            ReservationRepository reservationRepository,
            UserRepository userRepository
    ) {
        this.chatMessageRepository = chatMessageRepository;
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
    }

    public List<ChatMessageResponse> getHistory(Long reservationId) {
        Reservation reservation = getReservation(reservationId);
        User user = getCurrentUser();
        verifyReadAccess(reservation, user);

        return chatMessageRepository.findByReservationIdOrderBySentAtAsc(reservationId)
                .stream()
                .map(ChatMessageResponse::from)
                .toList();
    }

    @Transactional
    public ChatMessageResponse sendMessage(SendChatMessageRequest request) {
        Reservation reservation = getReservation(request.reservationId());
        User sender = getCurrentUser();
        verifySendAccess(reservation, sender);

        ChatMessage message = new ChatMessage();
        message.setReservation(reservation);
        message.setSender(sender);
        message.setContent(request.content().trim());

        ChatMessage saved = chatMessageRepository.save(message);
        return ChatMessageResponse.from(saved);
    }

    @Transactional
    public ChatMessageResponse sendMessage(SendChatMessageRequest request, String senderEmail) {
        User sender = userRepository.findByEmail(senderEmail)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
        Reservation reservation = getReservation(request.reservationId());
        verifySendAccess(reservation, sender);

        ChatMessage message = new ChatMessage();
        message.setReservation(reservation);
        message.setSender(sender);
        message.setContent(request.content().trim());

        ChatMessage saved = chatMessageRepository.save(message);
        return ChatMessageResponse.from(saved);
    }

    private Reservation getReservation(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Reserva no encontrada"));
    }

    private User getCurrentUser() {
        String email = SecurityUtils.getCurrentUserEmail();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
    }

    private void verifyReadAccess(Reservation reservation, User user) {
        if (user.getRole() == Role.ADMIN) {
            return;
        }
        if (!reservation.getUser().getId().equals(user.getId())) {
            throw new ForbiddenException("No tienes acceso a esta conversación");
        }
    }

    private void verifySendAccess(Reservation reservation, User user) {
        verifyReadAccess(reservation, user);

        if (reservation.getStatus() == ReservationStatus.RECHAZADA) {
            throw new BadRequestException("No se puede chatear en una reserva rechazada");
        }
        if (reservation.getStatus() == ReservationStatus.ENTREGADO) {
            throw new BadRequestException("La reparación fue entregada. Solo puedes consultar el historial.");
        }
    }
}
