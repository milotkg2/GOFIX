package com.gofix.service;



import com.gofix.dto.ChatbotContext;

import com.gofix.dto.ChatbotRequest;

import com.gofix.model.Reservation;

import com.gofix.model.ServiceItem;

import com.gofix.model.User;

import com.gofix.model.enums.ReservationStatus;

import com.gofix.model.enums.Role;

import com.gofix.repository.ReservationRepository;

import com.gofix.repository.ServiceItemRepository;

import com.gofix.repository.UserRepository;

import org.junit.jupiter.api.AfterEach;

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

import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.mockito.Mockito.when;



@ExtendWith(MockitoExtension.class)

class ChatbotServiceTest {



    private static final String ORDER_NUMBER = "DEM001";



    @Mock

    private ServiceItemRepository serviceItemRepository;



    @Mock

    private ReservationRepository reservationRepository;



    @Mock

    private UserRepository userRepository;



    private ChatbotService chatbotService;



    @org.junit.jupiter.api.BeforeEach

    void setUp() {

        chatbotService = new ChatbotService(serviceItemRepository, reservationRepository, userRepository);

    }



    @AfterEach

    void tearDown() {

        SecurityContextHolder.clearContext();

    }



    @Test

    void shouldReplyToGreeting() {

        var response = chatbotService.processMessage(new ChatbotRequest("Hola", null));



        assertEquals("GREETING", response.intent());

        assertTrue(response.reply().contains("GOFIX"));

    }



    @Test

    void shouldListActiveServices() {

        ServiceItem service = buildService();

        when(serviceItemRepository.findByActiveTrueOrderByNameAsc()).thenReturn(List.of(service));



        var response = chatbotService.processMessage(new ChatbotRequest("Ver servicios", null));



        assertEquals("SERVICES", response.intent());

        assertTrue(response.reply().contains("Cambio de pantalla"));

    }



    @Test

    void shouldAskForEmailWhenOrderFoundWithoutAuth() {

        Reservation reservation = buildReservation();

        when(reservationRepository.findByOrderNumber(ORDER_NUMBER))

                .thenReturn(Optional.of(reservation));



        var response = chatbotService.processMessage(

                new ChatbotRequest("estado DEM001", null)

        );



        assertEquals("STATUS", response.intent());

        assertTrue(response.reply().contains("correo"));

        assertEquals(ORDER_NUMBER, response.context().pendingOrderNumber());

    }



    @Test

    void shouldReturnStatusWhenEmailMatches() {

        Reservation reservation = buildReservation();

        when(reservationRepository.findByOrderNumber(ORDER_NUMBER))

                .thenReturn(Optional.of(reservation));



        var response = chatbotService.processMessage(new ChatbotRequest(

                "cliente@test.cl",

                new ChatbotContext("STATUS", ORDER_NUMBER)

        ));



        assertEquals("STATUS", response.intent());

        assertTrue(response.reply().contains("En reparación"));

        assertTrue(response.reply().contains(ORDER_NUMBER));

    }



    @Test

    void shouldReturnMyReservationsForAuthenticatedClient() {

        User client = buildClient();

        Reservation reservation = buildReservation();

        SecurityContextHolder.getContext().setAuthentication(

                new UsernamePasswordAuthenticationToken("cliente@test.cl", null, List.of())

        );

        when(userRepository.findByEmail("cliente@test.cl")).thenReturn(Optional.of(client));

        when(reservationRepository.findByUserIdOrderByCreatedAtDesc(10L)).thenReturn(List.of(reservation));



        var response = chatbotService.processMessage(new ChatbotRequest("mis reparaciones", null));



        assertEquals("MY_RESERVATIONS", response.intent());

        assertTrue(response.reply().contains(ORDER_NUMBER));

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

        service.setDescription("Display original");

        service.setPrice(new BigDecimal("79990"));

        service.setActive(true);

        return service;

    }



    private Reservation buildReservation() {

        Reservation reservation = new Reservation();

        reservation.setOrderNumber(ORDER_NUMBER);

        reservation.setUser(buildClient());

        reservation.setServiceItem(buildService());

        reservation.setScheduledDate(LocalDate.of(2026, 6, 15));

        reservation.setScheduledTime(LocalTime.of(10, 0));

        reservation.setDeviceModel("iPhone 13");

        reservation.setProblemDescription("Pantalla rota");

        reservation.setStatus(ReservationStatus.EN_REPARACION);

        return reservation;

    }

}

