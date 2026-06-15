package com.gofix.config;

import com.gofix.model.Reservation;
import com.gofix.model.ServiceItem;
import com.gofix.model.StatusHistory;
import com.gofix.model.User;
import com.gofix.model.enums.ReservationStatus;
import com.gofix.model.enums.Role;
import com.gofix.repository.ReservationRepository;
import com.gofix.repository.ServiceItemRepository;
import com.gofix.repository.StatusHistoryRepository;
import com.gofix.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Component
@Order(3)
public class DemoDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataInitializer.class);
    private static final String DEMO_EMAIL = "cliente1@gofix.cl";
    private static final String DEMO_PASSWORD = "Cliente123!";

    private final UserRepository userRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final ReservationRepository reservationRepository;
    private final StatusHistoryRepository statusHistoryRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoDataInitializer(
            UserRepository userRepository,
            ServiceItemRepository serviceItemRepository,
            ReservationRepository reservationRepository,
            StatusHistoryRepository statusHistoryRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.serviceItemRepository = serviceItemRepository;
        this.reservationRepository = reservationRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.existsByEmail(DEMO_EMAIL)) {
            return;
        }

        User client1 = createClient("María López", DEMO_EMAIL, "+56911111111");
        User client2 = createClient("Carlos Ruiz", "cliente2@gofix.cl", "+56922222222");
        User client3 = createClient("Ana Muñoz", "cliente3@gofix.cl", "+56933333333");

        LocalDate today = LocalDate.now();

        createReservation(
                "DEM001",
                client1,
                "Baño químico",
                today.plusDays(3),
                LocalTime.of(10, 0),
                "iPhone 13",
                "Se mojó y no enciende",
                ReservationStatus.PENDIENTE,
                List.of(new HistoryStep(ReservationStatus.PENDIENTE, "Reserva creada"))
        );

        createReservation(
                "DEM002",
                client1,
                "Cambio de pantalla",
                today.plusDays(1),
                LocalTime.of(11, 0),
                "Samsung Galaxy S21",
                "Pantalla rota por caída",
                ReservationStatus.EN_REPARACION,
                List.of(
                        new HistoryStep(ReservationStatus.PENDIENTE, "Reserva creada"),
                        new HistoryStep(ReservationStatus.RECEPCIONADO, "Equipo recepcionado"),
                        new HistoryStep(ReservationStatus.EN_DIAGNOSTICO, "Diagnóstico confirmado"),
                        new HistoryStep(ReservationStatus.EN_REPARACION, "Reparación en curso")
                )
        );

        createReservation(
                "DEM003",
                client2,
                "Reparación por agua",
                today.plusDays(2),
                LocalTime.of(15, 0),
                "Xiaomi Redmi Note 12",
                "Daño por agua en playa",
                ReservationStatus.RECEPCIONADO,
                List.of(
                        new HistoryStep(ReservationStatus.PENDIENTE, "Reserva creada"),
                        new HistoryStep(ReservationStatus.RECEPCIONADO, "Reserva aceptada")
                )
        );

        createReservation(
                "DEM004",
                client2,
                "Cambio de batería",
                today.plusDays(1),
                LocalTime.of(9, 0),
                "Motorola Edge 40",
                "Batería hinchada",
                ReservationStatus.LISTO_PARA_RETIRO,
                List.of(
                        new HistoryStep(ReservationStatus.PENDIENTE, "Reserva creada"),
                        new HistoryStep(ReservationStatus.RECEPCIONADO, "Equipo recepcionado"),
                        new HistoryStep(ReservationStatus.EN_DIAGNOSTICO, "Diagnóstico realizado"),
                        new HistoryStep(ReservationStatus.EN_REPARACION, "Batería reemplazada"),
                        new HistoryStep(ReservationStatus.LISTO_PARA_RETIRO, "Listo para retiro")
                )
        );

        createReservation(
                "DEM005",
                client3,
                "Diagnóstico general",
                today.minusDays(2),
                LocalTime.of(14, 0),
                "Huawei P30 Lite",
                "Reinicios aleatorios",
                ReservationStatus.ENTREGADO,
                List.of(
                        new HistoryStep(ReservationStatus.PENDIENTE, "Reserva creada"),
                        new HistoryStep(ReservationStatus.RECEPCIONADO, "Equipo recepcionado"),
                        new HistoryStep(ReservationStatus.EN_DIAGNOSTICO, "Diagnóstico completado"),
                        new HistoryStep(ReservationStatus.ENTREGADO, "Equipo entregado al cliente")
                )
        );

        createReservation(
                "DEM006",
                client3,
                "Limpieza interna",
                today.plusDays(4),
                LocalTime.of(16, 30),
                "iPhone SE 2022",
                "Altavoz con bajo volumen",
                ReservationStatus.RECHAZADA,
                List.of(
                        new HistoryStep(ReservationStatus.PENDIENTE, "Reserva creada"),
                        new HistoryStep(ReservationStatus.RECHAZADA, "Reserva rechazada por falta de repuesto")
                )
        );

        log.info("Datos demo creados: {}, cliente2@gofix.cl, cliente3@gofix.cl (clave: {})",
                DEMO_EMAIL, DEMO_PASSWORD);
    }

    private User createClient(String fullName, String email, String phone) {
        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(DEMO_PASSWORD));
        user.setPhone(phone);
        user.setRole(Role.CLIENTE);
        user.setActive(true);
        return userRepository.save(user);
    }

    private void createReservation(
            String orderNumber,
            User user,
            String serviceName,
            LocalDate date,
            LocalTime time,
            String deviceModel,
            String problem,
            ReservationStatus status,
            List<HistoryStep> historySteps
    ) {
        ServiceItem service = serviceItemRepository.findByNameIgnoreCase(serviceName)
                .orElseThrow(() -> new IllegalStateException("Servicio no encontrado: " + serviceName));

        Reservation reservation = new Reservation();
        reservation.setOrderNumber(orderNumber);
        reservation.setUser(user);
        reservation.setServiceItem(service);
        reservation.setScheduledDate(date);
        reservation.setScheduledTime(time);
        reservation.setDeviceModel(deviceModel);
        reservation.setProblemDescription(problem);
        reservation.setStatus(status);

        Reservation saved = reservationRepository.save(reservation);

        for (HistoryStep step : historySteps) {
            StatusHistory history = new StatusHistory();
            history.setReservation(saved);
            history.setStatus(step.status());
            history.setNote(step.note());
            statusHistoryRepository.save(history);
        }
    }

    private record HistoryStep(ReservationStatus status, String note) {}
}
