package com.gofix.service;

import com.gofix.dto.CreateReservationRequest;
import com.gofix.exception.BadRequestException;
import com.gofix.exception.ForbiddenException;
import com.gofix.model.Reservation;
import com.gofix.model.StatusHistory;
import com.gofix.model.ServiceItem;
import com.gofix.model.User;
import com.gofix.model.enums.ReservationStatus;
import com.gofix.model.enums.Role;
import com.gofix.repository.ReservationRepository;
import com.gofix.repository.ServiceItemRepository;
import com.gofix.repository.StatusHistoryRepository;
import com.gofix.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ServiceItemRepository serviceItemRepository;

    @Mock
    private StatusHistoryRepository statusHistoryRepository;

    private ReservationService reservationService;

    @BeforeEach
    void setUp() {
        reservationService = new ReservationService(
                reservationRepository,
                userRepository,
                serviceItemRepository,
                statusHistoryRepository
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("cliente@test.cl", null, List.of())
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createShouldPersistPendingReservation() {
        User client = buildClient();
        ServiceItem service = buildService();

        when(userRepository.findByEmail("cliente@test.cl")).thenReturn(Optional.of(client));
        when(serviceItemRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(service));
        when(reservationRepository.existsByScheduledDateAndScheduledTimeAndStatusNotIn(
                any(), any(), any())).thenReturn(false);
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation reservation = invocation.getArgument(0);
            return reservation;
        });

        CreateReservationRequest request = new CreateReservationRequest(
                1L,
                nextMonday(),
                LocalTime.of(10, 0),
                "iPhone 13",
                "Pantalla rota"
        );

        var response = reservationService.create(request);

        assertEquals(ReservationStatus.PENDIENTE, response.status());
        assertEquals("iPhone 13", response.deviceModel());
    }

    @Test
    void createShouldFailWhenSlotUnavailable() {
        User client = buildClient();
        ServiceItem service = buildService();
        LocalDate date = nextMonday();

        when(userRepository.findByEmail("cliente@test.cl")).thenReturn(Optional.of(client));
        when(serviceItemRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(service));
        when(reservationRepository.existsByScheduledDateAndScheduledTimeAndStatusNotIn(
                eq(date), eq(LocalTime.of(10, 0)), any())).thenReturn(true);

        CreateReservationRequest request = new CreateReservationRequest(
                1L,
                date,
                LocalTime.of(10, 0),
                "Samsung S22",
                "No enciende"
        );

        assertThrows(BadRequestException.class, () -> reservationService.create(request));
    }

    @Test
    void acceptShouldMovePendingToReceived() {
        Reservation reservation = buildReservation(ReservationStatus.PENDIENTE);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(reservation)).thenReturn(reservation);

        var response = reservationService.accept(1L);

        assertEquals(ReservationStatus.RECEPCIONADO, response.status());
    }

    @Test
    void rejectShouldFailWhenNotPending() {
        Reservation reservation = buildReservation(ReservationStatus.RECEPCIONADO);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThrows(BadRequestException.class, () -> reservationService.reject(1L));
    }

    @Test
    void updateStatusShouldRejectInvalidTransition() {
        Reservation reservation = buildReservation(ReservationStatus.RECEPCIONADO);
        reservation.setId(1L);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThrows(BadRequestException.class, () ->
                reservationService.updateStatus(1L, ReservationStatus.EN_REPARACION));
    }

    @Test
    void updateStatusShouldAllowValidTransition() {
        Reservation reservation = buildReservation(ReservationStatus.RECEPCIONADO);
        reservation.setId(1L);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(reservation)).thenReturn(reservation);

        var response = reservationService.updateStatus(1L, ReservationStatus.EN_DIAGNOSTICO);

        assertEquals(ReservationStatus.EN_DIAGNOSTICO, response.status());
    }

    @Test
    void getTrackingShouldDenyAccessToOtherClient() {
        Reservation reservation = buildReservation(ReservationStatus.EN_REPARACION);
        reservation.setId(1L);
        User otherClient = buildClient();
        otherClient.setId(99L);
        reservation.setUser(otherClient);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(userRepository.findByEmail("cliente@test.cl")).thenReturn(Optional.of(buildClient()));

        assertThrows(ForbiddenException.class, () -> reservationService.getTracking(1L));
    }

    @Test
    void getTrackingShouldReturnHistoryForOwner() {
        Reservation reservation = buildReservation(ReservationStatus.EN_REPARACION);
        reservation.setId(1L);
        StatusHistory history = new StatusHistory();
        history.setStatus(ReservationStatus.PENDIENTE);
        history.setNote("Reserva creada");

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(userRepository.findByEmail("cliente@test.cl")).thenReturn(Optional.of(buildClient()));
        when(statusHistoryRepository.findByReservationIdOrderByChangedAtAsc(1L))
                .thenReturn(List.of(history));

        var tracking = reservationService.getTracking(1L);

        assertEquals(1, tracking.history().size());
        assertEquals(ReservationStatus.PENDIENTE, tracking.history().get(0).status());
    }

    private User buildClient() {
        User user = new User();
        user.setId(10L);
        user.setEmail("cliente@test.cl");
        user.setFullName("Cliente Test");
        user.setRole(Role.CLIENTE);
        user.setActive(true);
        return user;
    }

    private ServiceItem buildService() {
        ServiceItem service = new ServiceItem();
        service.setId(1L);
        service.setName("Cambio de pantalla");
        service.setDescription("Display");
        service.setPrice(new BigDecimal("79990"));
        service.setActive(true);
        return service;
    }

    private Reservation buildReservation(ReservationStatus status) {
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setOrderNumber("GF-TEST");
        reservation.setUser(buildClient());
        reservation.setServiceItem(buildService());
        reservation.setScheduledDate(nextMonday());
        reservation.setScheduledTime(LocalTime.of(10, 0));
        reservation.setDeviceModel("iPhone 12");
        reservation.setProblemDescription("Falla de audio");
        reservation.setStatus(status);
        return reservation;
    }

    private LocalDate nextMonday() {
        LocalDate date = LocalDate.now().plusDays(1);
        while (date.getDayOfWeek().getValue() > 5 || date.getDayOfWeek().getValue() == 7) {
            date = date.plusDays(1);
        }
        if (date.getDayOfWeek().getValue() == 6) {
            return date;
        }
        while (date.getDayOfWeek().getValue() != 1) {
            date = date.plusDays(1);
        }
        return date;
    }
}
