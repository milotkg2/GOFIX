package com.gofix.service;

import com.gofix.dto.ChatbotContext;
import com.gofix.dto.ChatbotRequest;
import com.gofix.dto.ChatbotResponse;
import com.gofix.model.Reservation;
import com.gofix.model.ServiceItem;
import com.gofix.model.User;
import com.gofix.model.enums.ReservationStatus;
import com.gofix.model.enums.Role;
import com.gofix.repository.ReservationRepository;
import com.gofix.repository.ServiceItemRepository;
import com.gofix.repository.UserRepository;
import com.gofix.security.SecurityUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ChatbotService {

    private static final Pattern ORDER_NUMBER_PATTERN =
            Pattern.compile("\\b[A-Z0-9]{6}\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");

    private static final List<String> DEFAULT_SUGGESTIONS = List.of(
            "Ver servicios",
            "Consultar estado",
            "Horarios de atención",
            "Agendar reparación"
    );

    private final ServiceItemRepository serviceItemRepository;
    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;

    public ChatbotService(
            ServiceItemRepository serviceItemRepository,
            ReservationRepository reservationRepository,
            UserRepository userRepository
    ) {
        this.serviceItemRepository = serviceItemRepository;
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
    }

    public ChatbotResponse processMessage(ChatbotRequest request) {
        String message = request.message().trim();
        ChatbotContext context = request.context();

        if (context != null && "STATUS".equals(context.pendingIntent())) {
            String normalized = normalize(message);
            if (matchesAny(normalized, "cancelar", "salir", "volver")) {
                return response(
                        "Consulta cancelada. ¿En qué más puedo ayudarte?",
                        "HELP",
                        DEFAULT_SUGGESTIONS,
                        null
                );
            }
            if (matchesAny(normalized, "servicio", "servicios", "catalogo", "precio", "precios", "ver servicios")) {
                return buildServicesReply(normalized);
            }
            if (matchesAny(normalized, "mis reservas", "mis reparaciones", "mis ordenes")) {
                return buildMyReservationsReply();
            }
            if (matchesAny(normalized, "agendar", "reservar", "reserva", "cita", "turno")) {
                return response(
                        """
                        Para agendar una reparación:
                        1. Ve a "Agendar reparación"
                        2. Elige servicio, fecha, hora y describe el problema
                        
                        Recibirás un número de orden de 6 caracteres (ej: K7M2P9).""",
                        "BOOKING",
                        List.of("Ver servicios", "Horarios de atención"),
                        null
                );
            }
            if (matchesAny(normalized, "horario", "horarios", "hora", "atencion", "cuando abren")) {
                return response(
                        """
                        Horarios de atención GOFIX:
                        • Lunes a viernes: 09:00 – 18:00
                        • Sábado: 10:00 – 14:00
                        • Domingo: cerrado""",
                        "HOURS",
                        List.of("Agendar reparación", "Ver servicios"),
                        null
                );
            }
            if (matchesAny(normalized, "hola", "ayuda", "menu", "opciones")) {
                return response(
                        "¿En qué más puedo ayudarte?",
                        "HELP",
                        DEFAULT_SUGGESTIONS,
                        null
                );
            }
            return handleStatusFlow(message, context);
        }

        String normalized = normalize(message);

        if (matchesAny(normalized, "hola", "buenas", "buenos dias", "buenas tardes", "hey", "saludos")) {
            return response(
                    "Hola, soy el asistente GOFIX. Puedo ayudarte con servicios, horarios, agendamiento "
                            + "y consulta del estado de tu reparación. ¿Qué necesitas?",
                    "GREETING",
                    DEFAULT_SUGGESTIONS,
                    null
            );
        }

        if (matchesAny(normalized, "ayuda", "menu", "opciones", "que puedes hacer", "como funciona")) {
            return response(
                    """
                    Puedo ayudarte con:
                    • Catálogo de servicios y precios
                    • Horarios de atención
                    • Cómo agendar una reparación
                    • Consultar el estado de tu orden (ej: DEM001)
                    
                    Escribe lo que necesitas o elige una opción.""",
                    "HELP",
                    DEFAULT_SUGGESTIONS,
                    null
            );
        }

        if (matchesAny(normalized, "servicio", "servicios", "catalogo", "precio", "precios", "cuanto cuesta", "tarifa")) {
            return buildServicesReply(normalized);
        }

        if (matchesAny(normalized, "horario", "horarios", "hora", "atencion", "cuando abren", "cuando atienden")) {
            return response(
                    """
                    Horarios de atención GOFIX:
                    • Lunes a viernes: 09:00 – 18:00
                    • Sábado: 10:00 – 14:00
                    • Domingo: cerrado
                    
                    Citas en bloques de 30 minutos.""",
                    "HOURS",
                    List.of("Agendar reparación", "Ver servicios"),
                    null
            );
        }

        if (matchesAny(normalized, "mis reservas", "mis reparaciones", "mis ordenes")) {
            return buildMyReservationsReply();
        }

        if (matchesAny(normalized, "agendar", "reservar", "reserva", "cita", "turno") ||
                (normalized.contains("reparacion") && !normalized.startsWith("mis "))) {
            return response(
                    """
                    Para agendar una reparación:
                    1. Crea tu cuenta o inicia sesión
                    2. Ve a "Agendar reparación"
                    3. Elige servicio, fecha, hora y describe el problema
                    
                    Recibirás un número de orden de 6 caracteres (ej: K7M2P9).""",
                    "BOOKING",
                    List.of("Ver servicios", "Consultar estado"),
                    null
            );
        }

        if (matchesAny(normalized, "contacto", "telefono", "correo", "email", "ubicacion", "direccion", "donde estan")) {
            return response(
                    """
                    GOFIX — Reparamos, conectamos y solucionamos.
                    
                    Soporte: soporte@gofix.cl
                    Web: inicia sesión para agendar y hacer seguimiento de tus reparaciones.""",
                    "CONTACT",
                    DEFAULT_SUGGESTIONS,
                    null
            );
        }

        if (matchesAny(normalized, "estado", "seguimiento", "orden", "reparacion", "como va", "donde esta mi")) {
            Optional<String> orderNumber = extractOrderNumber(message);
            if (orderNumber.isPresent()) {
                return lookupStatus(orderNumber.get(), extractEmail(message).orElse(null));
            }
            return response(
                    "Para consultar el estado, indícame tu número de orden (ej: DEM001).",
                    "STATUS",
                    List.of("Ver servicios", "Horarios de atención"),
                    new ChatbotContext("STATUS", null)
            );
        }

        Optional<String> orderNumber = extractOrderNumber(message);
        if (orderNumber.isPresent()) {
            return lookupStatus(orderNumber.get(), extractEmail(message).orElse(null));
        }

        return response(
                """
                No entendí tu consulta. Prueba con:
                • "Ver servicios"
                • "Consultar estado"
                • "Horarios de atención"
                • "Agendar reparación"
                
                También puedes escribir tu número de orden directamente.""",
                "FALLBACK",
                DEFAULT_SUGGESTIONS,
                null
        );
    }

    private ChatbotResponse handleStatusFlow(String message, ChatbotContext context) {
        Optional<String> orderNumber = extractOrderNumber(message);
        String pendingOrder = context.pendingOrderNumber();

        if (pendingOrder != null) {
            Optional<String> email = extractEmail(message);
            if (email.isEmpty()) {
                return response(
                        "Para verificar tu identidad, indícame el correo con el que registraste la reserva.",
                        "STATUS",
                        List.of("Cancelar", "Ver servicios"),
                        new ChatbotContext("STATUS", pendingOrder)
                );
            }
            return lookupStatus(pendingOrder, email.get());
        }

        if (orderNumber.isPresent()) {
            return lookupStatus(orderNumber.get(), extractEmail(message).orElse(null));
        }

        if (matchesAny(normalize(message), "estado", "seguimiento", "consultar estado", "orden", "como va")) {
            return response(
                    "Indícame tu número de orden (ej: DEM001) para consultar el estado.",
                    "STATUS",
                    List.of("Cancelar", "Ver servicios"),
                    new ChatbotContext("STATUS", null)
            );
        }

        return response(
                "No reconocí un número de orden válido. Usa un código de 6 caracteres (ej: DEM001).",
                "STATUS",
                List.of("Ver servicios", "Cancelar"),
                new ChatbotContext("STATUS", null)
        );
    }

    private ChatbotResponse lookupStatus(String orderNumber, String email) {
        Optional<Reservation> reservationOpt = reservationRepository.findByOrderNumber(orderNumber.toUpperCase());
        if (reservationOpt.isEmpty()) {
            return response(
                    "No encontré una reparación con el número " + orderNumber.toUpperCase()
                            + ". Verifica el código e intenta de nuevo.",
                    "STATUS",
                    List.of("Agendar reparación", "Ver servicios", "Cancelar"),
                    null
            );
        }

        Reservation reservation = reservationOpt.get();
        Optional<User> currentUser = getAuthenticatedUser();

        if (currentUser.isPresent()) {
            User user = currentUser.get();
            if (user.getRole() != Role.ADMIN && !reservation.getUser().getId().equals(user.getId())) {
                return response(
                        "Esa orden no está asociada a tu cuenta.",
                        "STATUS",
                        List.of("Mis reparaciones", "Ver servicios"),
                        null
                );
            }
        } else {
            if (email == null || email.isBlank()) {
                return response(
                        "Encontré la orden " + orderNumber.toUpperCase()
                                + ". Para mostrarte el estado, indícame el correo registrado en la reserva.",
                        "STATUS",
                        List.of("Cancelar"),
                        new ChatbotContext("STATUS", orderNumber.toUpperCase())
                );
            }
            if (!reservation.getUser().getEmail().equalsIgnoreCase(email.trim())) {
                return response(
                        "El correo no coincide con la reserva indicada. Verifica los datos e intenta de nuevo.",
                        "STATUS",
                        List.of("Cancelar", "Ver servicios"),
                        null
                );
            }
        }

        return response(formatReservationStatus(reservation), "STATUS", DEFAULT_SUGGESTIONS, null);
    }

    private ChatbotResponse buildMyReservationsReply() {
        Optional<User> currentUser = getAuthenticatedUser();
        if (currentUser.isEmpty()) {
            return response(
                    "Para ver tus reparaciones debes iniciar sesión en la app.",
                    "MY_RESERVATIONS",
                    List.of("Agendar reparación", "Ver servicios"),
                    null
            );
        }

        List<Reservation> reservations = reservationRepository
                .findByUserIdOrderByCreatedAtDesc(currentUser.get().getId());

        if (reservations.isEmpty()) {
            return response(
                    "Aún no tienes reparaciones registradas. ¿Te gustaría agendar una?",
                    "MY_RESERVATIONS",
                    List.of("Agendar reparación", "Ver servicios"),
                    null
            );
        }

        StringBuilder reply = new StringBuilder("Tus reparaciones recientes:\n\n");
        int limit = Math.min(reservations.size(), 5);
        for (int i = 0; i < limit; i++) {
            Reservation reservation = reservations.get(i);
            reply.append("• ")
                    .append(reservation.getOrderNumber())
                    .append(" — ")
                    .append(statusLabel(reservation.getStatus()))
                    .append(" (")
                    .append(reservation.getServiceItem().getName())
                    .append(")\n");
        }

        if (reservations.size() > limit) {
            reply.append("\nHay más en la sección \"Mis reparaciones\".");
        }

        return response(reply.toString().trim(), "MY_RESERVATIONS", DEFAULT_SUGGESTIONS, null);
    }

    private ChatbotResponse buildServicesReply(String normalized) {
        List<ServiceItem> services = serviceItemRepository.findByActiveTrueOrderByNameAsc();
        if (services.isEmpty()) {
            return response(
                    "Por ahora no hay servicios disponibles en el catálogo.",
                    "SERVICES",
                    DEFAULT_SUGGESTIONS,
                    null
            );
        }

        NumberFormat currency = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));
        StringBuilder reply = new StringBuilder("Servicios disponibles:\n\n");

        for (ServiceItem service : services) {
            reply.append("• ")
                    .append(service.getName())
                    .append(" — ")
                    .append(currency.format(service.getPrice()))
                    .append("\n  ")
                    .append(service.getDescription())
                    .append("\n\n");
        }

        reply.append("Visita el catálogo completo en la app para agendar.");

        if (containsAny(normalized, "pantalla", "display")) {
            services.stream()
                    .filter(s -> normalize(s.getName()).contains("pantalla"))
                    .findFirst()
                    .ifPresent(s -> reply.append("\n\nRecomendado: ").append(s.getName())
                            .append(" (").append(currency.format(s.getPrice())).append(")."));
        }

        return response(reply.toString().trim(), "SERVICES", List.of("Agendar reparación", "Horarios de atención"), null);
    }

    private String formatReservationStatus(Reservation reservation) {
        return """
                Estado de tu reparación:
                
                Orden: %s
                Servicio: %s
                Estado: %s
                Dispositivo: %s
                Cita: %s %s
                
                Puedes ver el detalle completo en "Mis reparaciones" → "Ver seguimiento".""".formatted(
                reservation.getOrderNumber(),
                reservation.getServiceItem().getName(),
                statusLabel(reservation.getStatus()),
                reservation.getDeviceModel(),
                reservation.getScheduledDate(),
                reservation.getScheduledTime().toString().substring(0, 5)
        );
    }

    private String statusLabel(ReservationStatus status) {
        return switch (status) {
            case PENDIENTE -> "Pendiente";
            case RECEPCIONADO -> "Recepcionado";
            case EN_DIAGNOSTICO -> "En diagnóstico";
            case ESPERANDO_REPUESTOS -> "Esperando repuestos";
            case EN_REPARACION -> "En reparación";
            case LISTO_PARA_RETIRO -> "Listo para retiro";
            case ENTREGADO -> "Entregado";
            case RECHAZADA -> "Rechazada";
        };
    }

    private Optional<User> getAuthenticatedUser() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()
                    || "anonymousUser".equals(authentication.getPrincipal())) {
                return Optional.empty();
            }
            String email = SecurityUtils.getCurrentUserEmail();
            return userRepository.findByEmail(email);
        } catch (Exception ex) {
            return Optional.empty();
        }
    }

    private Optional<String> extractOrderNumber(String message) {
        Matcher matcher = ORDER_NUMBER_PATTERN.matcher(message.toUpperCase());
        while (matcher.find()) {
            String candidate = matcher.group().toUpperCase();
            if (candidate.chars().anyMatch(Character::isDigit)) {
                return Optional.of(candidate);
            }
        }
        return Optional.empty();
    }

    private Optional<String> extractEmail(String message) {
        Matcher matcher = EMAIL_PATTERN.matcher(message);
        if (matcher.find()) {
            return Optional.of(matcher.group().toLowerCase());
        }
        return Optional.empty();
    }

    private boolean matchesAny(String normalized, String... keywords) {
        for (String keyword : keywords) {
            if (normalized.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private boolean containsAny(String normalized, String... keywords) {
        return matchesAny(normalized, keywords);
    }

    private String normalize(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .trim();
    }

    private ChatbotResponse response(
            String reply,
            String intent,
            List<String> suggestions,
            ChatbotContext context
    ) {
        return new ChatbotResponse(reply, intent, suggestions, context);
    }
}
