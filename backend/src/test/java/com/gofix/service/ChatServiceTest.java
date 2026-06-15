package com.gofix.service;

import com.gofix.dto.SendChatMessageRequest;
import com.gofix.exception.BadRequestException;
import com.gofix.exception.ForbiddenException;
import com.gofix.model.ChatMessage;
import com.gofix.model.Reservation;
import com.gofix.model.ServiceItem;
import com.gofix.model.User;
import com.gofix.model.enums.ReservationStatus;
import com.gofix.model.enums.Role;
import com.gofix.repository.ChatMessageRepository;
import com.gofix.repository.ReservationRepository;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

    @Mock
    private ChatMessageRepository chatMessageRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private UserRepository userRepository;

    private ChatService chatService;

    @BeforeEach
    void setUp() {
        chatService = new ChatService(chatMessageRepository, reservationRepository, userRepository);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("cliente@test.cl", null, List.of())
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void sendMessageShouldPersistForReservationOwner() {
        User client = buildClient();
        Reservation reservation = buildReservation(ReservationStatus.EN_REPARACION);

        when(userRepository.findByEmail("cliente@test.cl")).thenReturn(Optional.of(client));
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(chatMessageRepository.save(any(ChatMessage.class))).thenAnswer(invocation -> {
            ChatMessage message = invocation.getArgument(0);
            return message;
        });

        var response = chatService.sendMessage(new SendChatMessageRequest(1L, "¿Cuándo estará listo?"));

        assertEquals("¿Cuándo estará listo?", response.content());
        assertEquals(Role.CLIENTE, response.senderRole());
    }

    @Test
    void sendMessageShouldFailForOtherClient() {
        User client = buildClient();
        User other = buildClient();
        other.setId(99L);
        Reservation reservation = buildReservation(ReservationStatus.EN_REPARACION);
        reservation.setUser(other);

        when(userRepository.findByEmail("cliente@test.cl")).thenReturn(Optional.of(client));
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThrows(ForbiddenException.class, () ->
                chatService.sendMessage(new SendChatMessageRequest(1L, "Hola")));
    }

    @Test
    void sendMessageShouldFailWhenDelivered() {
        User admin = buildAdmin();
        Reservation reservation = buildReservation(ReservationStatus.ENTREGADO);

        when(userRepository.findByEmail("admin@gofix.cl")).thenReturn(Optional.of(admin));
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThrows(BadRequestException.class, () ->
                chatService.sendMessage(new SendChatMessageRequest(1L, "Hola"), "admin@gofix.cl"));
    }

    @Test
    void getHistoryShouldReturnMessagesForOwner() {
        User client = buildClient();
        Reservation reservation = buildReservation(ReservationStatus.EN_REPARACION);
        ChatMessage message = new ChatMessage();
        message.setReservation(reservation);
        message.setSender(client);
        message.setContent("Hola");

        when(userRepository.findByEmail("cliente@test.cl")).thenReturn(Optional.of(client));
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(chatMessageRepository.findByReservationIdOrderBySentAtAsc(1L)).thenReturn(List.of(message));

        var history = chatService.getHistory(1L);

        assertEquals(1, history.size());
        assertEquals("Hola", history.get(0).content());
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

    private User buildAdmin() {
        User user = new User();
        user.setId(1L);
        user.setEmail("admin@gofix.cl");
        user.setFullName("Admin GOFIX");
        user.setRole(Role.ADMIN);
        user.setActive(true);
        return user;
    }

    private Reservation buildReservation(ReservationStatus status) {
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setOrderNumber("GF-TEST");
        reservation.setUser(buildClient());
        reservation.setServiceItem(buildService());
        reservation.setScheduledDate(LocalDate.now().plusDays(1));
        reservation.setScheduledTime(LocalTime.of(10, 0));
        reservation.setDeviceModel("iPhone 13");
        reservation.setProblemDescription("Pantalla");
        reservation.setStatus(status);
        return reservation;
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
}
