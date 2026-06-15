# GOFIX — Chat en tiempo real y Chatbot

Documento técnico del módulo de comunicación de GOFIX.  
Versión: 1.0 · Junio 2026

---

## 1. Resumen

GOFIX incluye dos sistemas de comunicación independientes:

| Sistema | Propósito | Tecnología |
|---------|-----------|------------|
| **Chat en tiempo real** | Conversación cliente ↔ técnico (admin) por reserva | REST + WebSocket STOMP |
| **Chatbot por reglas** | Asistente automático de consultas frecuentes | REST + motor de reglas (sin IA) |

Ambos cumplen la ERS: **no utilizan modelos generativos** (OpenAI, Gemini, etc.).

---

## 2. Chat en tiempo real

### 2.1 Objetivo

Permitir que un **cliente** y un **técnico (ADMIN)** intercambien mensajes durante una reparación activa, con actualización instantánea y notificaciones.

### 2.2 Tecnologías

| Capa | Tecnología |
|------|------------|
| Backend | Spring Boot 3, Spring WebSocket, STOMP |
| Autenticación WS | JWT en header `Authorization` al conectar |
| Frontend web | SockJS + `@stomp/stompjs` |
| App móvil (Android) | WebSocket nativo (`/ws/chat-native`) |
| Persistencia | MySQL — tabla `chat_messages` |
| Proxy | nginx (`/ws/` → backend) |

### 2.3 Arquitectura

```
Cliente / Admin (Ionic)
        │
        ├── POST /api/chat/reservations/{id}/messages  → enviar mensaje (REST)
        │
        └── WebSocket STOMP
                ├── CONNECT  /ws/chat (web, SockJS) o /ws/chat-native (móvil)
                ├── SUBSCRIBE /topic/chat.{reservationId}     → mensajes de una reserva
                ├── SUBSCRIBE /topic/chat.admin.notifications → admins (mensajes de clientes)
                └── SUBSCRIBE /topic/chat.client.{userId}     → cliente (mensajes del técnico)
```

**Flujo de envío:**

1. El usuario escribe un mensaje en la UI.
2. El frontend envía `POST /api/chat/reservations/{id}/messages` con `{ content }`.
3. El backend valida permisos, guarda en BD y publica por STOMP.
4. Todos los suscriptores del topic reciben el mensaje en tiempo real.

### 2.4 Endpoints REST

| Método | Ruta | Auth | Descripción |
|--------|------|------|-------------|
| `GET` | `/api/chat/reservations/{id}/messages` | JWT | Historial de la conversación |
| `POST` | `/api/chat/reservations/{id}/messages` | JWT | Enviar mensaje |

### 2.5 Canales WebSocket (STOMP)

| Destino | Quién se suscribe | Cuándo se publica |
|---------|-------------------|-------------------|
| `/topic/chat.{reservationId}` | Quien está en el chat de esa reserva | Cada mensaje nuevo |
| `/topic/chat.admin.notifications` | Todos los ADMIN con sesión activa | Mensaje enviado por un CLIENTE |
| `/topic/chat.client.{userId}` | El CLIENTE con ese `userId` | Mensaje enviado por un ADMIN |

### 2.6 Reglas de negocio

- **CLIENTE:** solo puede chatear en sus propias reservas.
- **ADMIN:** puede chatear en cualquier reserva activa.
- **RECHAZADA:** no se puede escribir; solo lectura del historial.
- **ENTREGADO:** conversación cerrada; solo lectura.
- Los mensajes del técnico se muestran en burbuja **azul**; los del cliente en **gris oscuro**.

### 2.7 Notificaciones

| Plataforma | Comportamiento |
|------------|----------------|
| **Web** | Toast superior violeta con vista previa y botón "Ver chat" |
| **Móvil** | Banner fijo superior + vibración (Capacitor Haptics) |

La notificación **no se muestra** si:
- El mensaje es propio.
- El usuario ya está en el chat de esa reserva.

### 2.8 Archivos principales

**Backend:**
- `ChatController.java` — REST
- `ChatWebSocketController.java` — envío legacy por WS (opcional)
- `ChatService.java` — lógica y permisos
- `ChatMessageNotifier.java` — broadcast STOMP
- `WebSocketConfig.java` — endpoints y broker
- `WebSocketAuthChannelInterceptor.java` — validación JWT en CONNECT

**Frontend:**
- `chat.service.ts` — conexión STOMP y suscripciones
- `chat-notification.service.ts` — toasts / banner
- `chat.page.*` — pantalla de conversación
- `chat-notification-banner.component.*` — banner móvil

### 2.9 Rutas frontend

- `/chat/:reservationId` — pantalla de chat

Accesos:
- Cliente: desde "Mis reparaciones" → "Chat con técnico"
- Admin: desde "Admin reservas" → "Chat"

---

## 3. Chatbot por reglas

### 3.1 Objetivo

Asistente flotante que responde consultas frecuentes mediante **palabras clave y reglas**, sin inteligencia artificial generativa.

### 3.2 Tecnologías

| Capa | Tecnología |
|------|------------|
| Backend | Spring Boot 3, Java 21 |
| Motor | `ChatbotService` — condiciones + consultas JPA |
| Frontend | Widget flotante Ionic (violeta) |
| API | `POST /api/chatbot/message` (público) |

### 3.3 Arquitectura

```
Usuario escribe en widget
        │
        ▼
POST /api/chatbot/message  { message, context? }
        │
        ▼
ChatbotService.processMessage()
        ├── Normaliza texto (minúsculas, sin acentos)
        ├── Detecta intención por palabras clave
        ├── Consulta BD si es necesario (servicios, reservas)
        └── Devuelve { reply, intent, suggestions, context }
```

### 3.4 Endpoint

| Método | Ruta | Auth | Body |
|--------|------|------|------|
| `POST` | `/api/chatbot/message` | Opcional | `{ "message": "...", "context": { ... } }` |

**Respuesta:**
```json
{
  "reply": "Texto de respuesta",
  "intent": "SERVICES",
  "suggestions": ["Ver servicios", "Consultar estado"],
  "context": { "pendingIntent": "STATUS", "pendingOrderNumber": "DEM001" }
}
```

El `context` permite conversaciones multi-paso (ej. consulta de estado en dos mensajes).

### 3.5 Intenciones soportadas

| Intención | Palabras clave (ejemplos) | Acción |
|-----------|---------------------------|--------|
| `GREETING` | hola, buenos días | Saludo y menú de opciones |
| `SERVICES` | servicios, precios, catálogo | Lista servicios activos con precios |
| `HOURS` | horario, atención | Horario de la tienda |
| `BOOKING` | agendar, reservar, cita | Instrucciones para agendar |
| `STATUS` | estado, orden, DEM001 | Consulta estado de reparación |
| `MY_RESERVATIONS` | mis reparaciones, mis reservas | Lista reservas del usuario autenticado |
| `CONTACT` | contacto, teléfono, correo | Datos de contacto GOFIX |
| `HELP` | ayuda, opciones | Menú de ayuda |
| `FALLBACK` | (ninguna coincidencia) | Mensaje genérico con sugerencias |

### 3.6 Consulta de estado (RF-11)

**Usuario sin sesión:**
1. Escribe algo como "consultar estado".
2. El bot pide número de orden (6 caracteres, ej. `DEM001`).
3. Si la orden pertenece a varios clientes, pide el correo registrado.
4. Valida orden + correo y muestra el estado.

**Usuario autenticado:**
- Puede escribir directamente el número de orden.
- Puede pedir "mis reparaciones" para ver sus órdenes.

### 3.7 Frontend

- **Widget:** botón flotante violeta (esquina inferior derecha).
- **Disponible en:** todas las pantallas (web y móvil).
- **Sugerencias:** chips rápidos debajo del input.
- **Archivos:** `chatbot-widget.component.*`, `chatbot.service.ts`, `ChatbotService.java`

### 3.8 Limitaciones (por diseño)

- No entiende lenguaje natural complejo fuera de las reglas definidas.
- No genera texto con IA.
- No accede a funciones fuera del alcance ERS (pagos, facturación, etc.).

---

## 4. Configuración para desarrollo

### Web (Docker)

```bash
docker compose up -d --build
# App: http://localhost:4200
# WebSocket: ws://localhost:4200/ws/chat (proxy nginx)
```

### App móvil (Android)

1. Editar `frontend/src/environments/environment.mobile.ts` con la IP del PC en la red local.
2. Emulador: usar `http://10.0.2.2:8080/api`.
3. Ejecutar:
   ```bash
   cd frontend
   npm run android:sync
   ```

### Probar chat entre dos usuarios

1. Iniciar sesión como `cliente1@gofix.cl` / `Cliente123!` (web o móvil).
2. Iniciar sesión como `admin@gofix.cl` / `Admin123!` (otra ventana/navegador).
3. Abrir chat de la reserva `DEM001`.
4. Enviar mensaje desde uno; el otro debe recibirlo en tiempo real o por notificación.

### Probar chatbot

1. Abrir cualquier pantalla de GOFIX.
2. Pulsar el botón violeta del chatbot.
3. Probar: "Ver servicios", "Consultar estado DEM001", "Horarios".

---

## 5. Modelo de datos (chat)

**Tabla `chat_messages`:**

| Campo | Tipo | Descripción |
|-------|------|-------------|
| `id` | BIGINT | PK |
| `reservation_id` | BIGINT | FK a reserva |
| `sender_id` | BIGINT | FK a usuario |
| `content` | VARCHAR(2000) | Texto del mensaje |
| `sent_at` | DATETIME | Fecha de envío |

---

## 6. Seguridad

- Chat REST: requiere JWT (`Authorization: Bearer {token}`).
- WebSocket: JWT en frame STOMP `CONNECT`.
- Validación de rol y propiedad de reserva en cada operación.
- Chatbot público: no expone datos sensibles sin validación (orden + correo para estado ajeno).

---

## 7. Referencias

- ERS GOFIX — RF-10, RF-11 (chatbot), RF-12, RF-13 (chat técnico)
- `AI_RULES.md` — reglas del proyecto
- `README.md` — instalación general
