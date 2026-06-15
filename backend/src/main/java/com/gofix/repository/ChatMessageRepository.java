package com.gofix.repository;

import com.gofix.model.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findByReservationIdOrderBySentAtAsc(Long reservationId);
}
