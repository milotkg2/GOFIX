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

    boolean existsByOrderNumber(String orderNumber);

    boolean existsByScheduledDateAndScheduledTimeAndStatusNotIn(
            LocalDate scheduledDate,
            LocalTime scheduledTime,
            List<ReservationStatus> excludedStatuses
    );

    @Query("""
            SELECT r FROM Reservation r
            JOIN r.user u
            JOIN r.serviceItem s
            WHERE (:status IS NULL OR r.status = :status)
              AND (
                :searchPattern IS NULL
                OR LOWER(r.orderNumber) LIKE :searchPattern
                OR LOWER(u.email) LIKE :searchPattern
                OR LOWER(u.fullName) LIKE :searchPattern
                OR LOWER(r.deviceModel) LIKE :searchPattern
                OR LOWER(r.problemDescription) LIKE :searchPattern
                OR LOWER(s.name) LIKE :searchPattern
                OR (:searchDate IS NOT NULL AND r.scheduledDate = :searchDate)
              )
            ORDER BY r.scheduledDate DESC, r.scheduledTime DESC
            """)
    List<Reservation> findAdminReservations(
            @Param("status") ReservationStatus status,
            @Param("searchPattern") String searchPattern,
            @Param("searchDate") LocalDate searchDate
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
