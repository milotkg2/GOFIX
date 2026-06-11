package com.gofix.repository;

import com.gofix.model.Reservation;
import com.gofix.model.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<Reservation> findByOrderNumber(String orderNumber);

    boolean existsByScheduledDateAndScheduledTimeAndStatusNotIn(
            LocalDate scheduledDate,
            LocalTime scheduledTime,
            List<ReservationStatus> excludedStatuses
    );

    @Query("""
            SELECT r FROM Reservation r
            WHERE (:status IS NULL OR r.status = :status)
              AND (:date IS NULL OR r.scheduledDate = :date)
              AND (:userId IS NULL OR r.user.id = :userId)
            ORDER BY r.scheduledDate DESC, r.scheduledTime DESC
            """)
    List<Reservation> findAdminReservations(
            @Param("status") ReservationStatus status,
            @Param("date") LocalDate date,
            @Param("userId") Long userId
    );

    @Query("""
            SELECT r.scheduledTime FROM Reservation r
            WHERE r.scheduledDate = :date
              AND r.status NOT IN :excludedStatuses
            """)
    List<LocalTime> findBookedTimes(
            @Param("date") LocalDate date,
            @Param("excludedStatuses") List<ReservationStatus> excludedStatuses
    );
}
