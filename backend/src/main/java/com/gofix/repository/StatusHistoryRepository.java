package com.gofix.repository;

import com.gofix.model.StatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StatusHistoryRepository extends JpaRepository<StatusHistory, Long> {

    List<StatusHistory> findByReservationIdOrderByChangedAtAsc(Long reservationId);
}
