package com.gofix.service;

import com.gofix.dto.AvailabilityResponse;
import com.gofix.dto.CreateReservationRequest;
import com.gofix.dto.ReservationResponse;
import com.gofix.exception.BadRequestException;
import com.gofix.exception.NotFoundException;
import com.gofix.model.Reservation;
import com.gofix.model.ServiceItem;
import com.gofix.model.User;
import com.gofix.model.enums.ReservationStatus;
import com.gofix.model.enums.Role;
import com.gofix.repository.ReservationRepository;
import com.gofix.repository.ServiceItemRepository;
import com.gofix.repository.UserRepository;
import com.gofix.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class ReservationService {

    private static final List<ReservationStatus> CANCELLED_STATUSES = List.of(
            ReservationStatus.RECHAZADA,
            ReservationStatus.ENTREGADO
    );

    private static final Set<ReservationStatus> ADMIN_TRANSITIONS = EnumSet.of(
            ReservationStatus.RECEPCIONADO,
            ReservationStatus.EN_DIAGNOSTICO,
            ReservationStatus.ESPERANDO_REPUESTOS,
            ReservationStatus.EN_REPARACION,
            ReservationStatus.LISTO_PARA_RETIRO,
            ReservationStatus.ENTREGADO
    );

    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final ServiceItemRepository serviceItemRepository;

    public ReservationService(
            ReservationRepository reservationRepository,
            UserRepository userRepository,
            ServiceItemRepository serviceItemRepository
    ) {
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
        this.serviceItemRepository = serviceItemRepository;
    }

    public AvailabilityResponse getAvailability(LocalDate date) {
        validateBusinessDay(date);

        List<LocalTime> bookedTimes = reservationRepository.findBookedTimes(date, CANCELLED_STATUSES);
        List<LocalTime> allSlots = generateSlotsForDate(date);

        List<LocalTime> available = allSlots.stream()
                .filter(slot -> !bookedTimes.contains(slot))
                .toList();

        return new AvailabilityResponse(date.toString(), available);
    }

    @Transactional
    public ReservationResponse create(CreateReservationRequest request) {
        User user = getCurrentClient();

        ServiceItem service = serviceItemRepository.findByIdAndActiveTrue(request.serviceId())
                .orElseThrow(() -> new NotFoundException("Servicio no encontrado"));

        validateSchedule(request.scheduledDate(), request.scheduledTime());

        if (reservationRepository.existsByScheduledDateAndScheduledTimeAndStatusNotIn(
                request.scheduledDate(),
                request.scheduledTime(),
                CANCELLED_STATUSES
        )) {
            throw new BadRequestException("El horario seleccionado ya no está disponible");
        }

        Reservation reservation = new Reservation();
        reservation.setOrderNumber(generateOrderNumber());
        reservation.setUser(user);
        reservation.setServiceItem(service);
        reservation.setScheduledDate(request.scheduledDate());
        reservation.setScheduledTime(request.scheduledTime());
        reservation.setDeviceModel(request.deviceModel().trim());
        reservation.setProblemDescription(request.problemDescription().trim());
        reservation.setStatus(ReservationStatus.PENDIENTE);

        return ReservationResponse.from(reservationRepository.save(reservation));
    }

    public List<ReservationResponse> getMyReservations() {
        User user = getCurrentClient();
        return reservationRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(ReservationResponse::from)
                .toList();
    }

    public List<ReservationResponse> getAdminReservations(
            ReservationStatus status,
            LocalDate date,
            String clientEmail
    ) {
        Long userId = null;
        if (clientEmail != null && !clientEmail.isBlank()) {
            userId = userRepository.findByEmail(clientEmail.toLowerCase().trim())
                    .map(User::getId)
                    .orElseThrow(() -> new NotFoundException("Cliente no encontrado"));
        }

        return reservationRepository.findAdminReservations(status, date, userId)
                .stream()
                .map(ReservationResponse::from)
                .toList();
    }

    @Transactional
    public ReservationResponse accept(Long id) {
        Reservation reservation = getReservation(id);
        if (reservation.getStatus() != ReservationStatus.PENDIENTE) {
            throw new BadRequestException("Solo se pueden aceptar reservas pendientes");
        }
        reservation.setStatus(ReservationStatus.RECEPCIONADO);
        return ReservationResponse.from(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationResponse reject(Long id) {
        Reservation reservation = getReservation(id);
        if (reservation.getStatus() != ReservationStatus.PENDIENTE) {
            throw new BadRequestException("Solo se pueden rechazar reservas pendientes");
        }
        reservation.setStatus(ReservationStatus.RECHAZADA);
        return ReservationResponse.from(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationResponse updateStatus(Long id, ReservationStatus newStatus) {
        Reservation reservation = getReservation(id);

        if (reservation.getStatus() == ReservationStatus.ENTREGADO
                || reservation.getStatus() == ReservationStatus.RECHAZADA) {
            throw new BadRequestException("No se puede modificar una reserva finalizada");
        }

        if (!ADMIN_TRANSITIONS.contains(newStatus)) {
            throw new BadRequestException("Estado no válido para actualización administrativa");
        }

        if (!isValidTransition(reservation.getStatus(), newStatus)) {
            throw new BadRequestException("Transición de estado no permitida");
        }

        reservation.setStatus(newStatus);
        return ReservationResponse.from(reservationRepository.save(reservation));
    }

    private Reservation getReservation(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Reserva no encontrada"));
    }

    private User getCurrentClient() {
        String email = SecurityUtils.getCurrentUserEmail();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));

        if (user.getRole() != Role.CLIENTE) {
            throw new BadRequestException("Solo los clientes pueden crear reservas desde esta función");
        }

        return user;
    }

    private void validateSchedule(LocalDate date, LocalTime time) {
        validateBusinessDay(date);

        if (date.isEqual(LocalDate.now()) && time.isBefore(LocalTime.now())) {
            throw new BadRequestException("No puedes agendar en un horario pasado");
        }

        List<LocalTime> slots = generateSlotsForDate(date);
        if (!slots.contains(time)) {
            throw new BadRequestException("El horario seleccionado no está dentro del horario de atención");
        }
    }

    private void validateBusinessDay(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        if (day == DayOfWeek.SUNDAY) {
            throw new BadRequestException("No hay atención los domingos");
        }
    }

    private List<LocalTime> generateSlotsForDate(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        LocalTime start;
        LocalTime end;

        if (day == DayOfWeek.SATURDAY) {
            start = LocalTime.of(10, 0);
            end = LocalTime.of(14, 0);
        } else if (day == DayOfWeek.SUNDAY) {
            return List.of();
        } else {
            start = LocalTime.of(9, 0);
            end = LocalTime.of(18, 0);
        }

        List<LocalTime> slots = new ArrayList<>();
        LocalTime current = start;
        while (!current.isAfter(end.minusMinutes(30))) {
            slots.add(current);
            current = current.plusMinutes(30);
        }
        return slots;
    }

    private boolean isValidTransition(ReservationStatus current, ReservationStatus next) {
        if (current == ReservationStatus.PENDIENTE) {
            return next == ReservationStatus.RECEPCIONADO;
        }

        return switch (current) {
            case RECEPCIONADO -> next == ReservationStatus.EN_DIAGNOSTICO;
            case EN_DIAGNOSTICO -> next == ReservationStatus.ESPERANDO_REPUESTOS
                    || next == ReservationStatus.EN_REPARACION;
            case ESPERANDO_REPUESTOS -> next == ReservationStatus.EN_REPARACION;
            case EN_REPARACION -> next == ReservationStatus.LISTO_PARA_RETIRO;
            case LISTO_PARA_RETIRO -> next == ReservationStatus.ENTREGADO;
            default -> false;
        };
    }

    private String generateOrderNumber() {
        String datePart = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String uniquePart = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "GF-" + datePart + "-" + uniquePart;
    }
}
