# GOFIX

Plataforma web y móvil para la gestión de reparaciones de celulares.

**Slogan:** Reparamos, conectamos y solucionamos.

## Estructura del proyecto

```
GOFIX/
├── backend/          # API REST + WebSocket (Spring Boot 3, Java 21)
├── frontend/         # App web y móvil (Angular 20 + Ionic + Capacitor)
├── docker/           # Scripts de inicialización MySQL
├── docs/             # Documentación técnica
├── docker-compose.yml
├── docker-up.ps1     # Inicio rápido (Windows)
└── docker-up.sh      # Inicio rápido (Linux/macOS)
```

## Stack tecnológico

| Capa | Tecnología |
|------|------------|
| Backend | Java 21, Spring Boot 3, Spring Security, JWT, JPA, WebSocket STOMP |
| Base de datos | MySQL 8 |
| Frontend web | Angular 20, Ionic 8 |
| App móvil | Ionic + Capacitor (Android 10+) |
| Contenedores | Docker, Docker Compose, nginx |

## Requisitos previos

**Docker (recomendado):**
- Docker Desktop 4.x+
- Docker Compose v2

**Desarrollo local:**
- JDK 21+, Maven 3.9+
- Node.js 20+, npm 10+

**App móvil Android:**
- Android Studio
- JDK 21

---

## Inicio rápido en otro computador

### 1. Clonar el repositorio

```bash
git clone https://github.com/milotkg2/GOFIX.git
cd GOFIX
```

### 2. Configurar variables (opcional)

```bash
cp .env.example .env
# Edita .env si necesitas cambiar credenciales o puertos
```

### 3. Levantar con Docker

**Windows:**
```powershell
.\docker-up.ps1
```

**Linux / macOS:**
```bash
chmod +x docker-up.sh
./docker-up.sh
```

**Manual:**
```bash
docker compose up -d --build
```

### 4. Verificar servicios

| Servicio | URL |
|----------|-----|
| App web | http://localhost:4200 |
| API health | http://localhost:8080/api/health |
| Swagger | http://localhost:8080/swagger-ui.html |
| MySQL | localhost:3306 |

### 5. Credenciales por defecto

| Rol | Email | Contraseña |
|-----|-------|------------|
| Admin | `admin@gofix.cl` | `Admin123!` |
| Cliente demo | `cliente1@gofix.cl` | `Cliente123!` |
| Cliente demo 2 | `cliente2@gofix.cl` | `Cliente123!` |
| Cliente demo 3 | `cliente3@gofix.cl` | `Cliente123!` |

Los datos demo (reservas `DEM001`–`DEM006`) se crean automáticamente al primer arranque.

### Comandos útiles

```bash
docker compose up -d --build    # Rebuild tras cambios de código
docker compose logs -f backend  # Logs del backend
docker compose down             # Detener servicios
docker compose down -v          # Detener y borrar datos MySQL
```

> **CPU antigua:** si MySQL falla con `CPU does not support x86-64-v2`, el proyecto usa `mysql:8.0.36-debian`. Ejecuta `docker compose down -v` antes de volver a levantar.

---

## Variables de entorno

Copia `.env.example` a `.env`. Docker Compose las lee automáticamente.

| Variable | Descripción | Default |
|----------|-------------|---------|
| `GOFIX_JWT_SECRET` | Clave JWT (mín. 32 caracteres) | valor de desarrollo |
| `GOFIX_ADMIN_EMAIL` | Email del admin inicial | `admin@gofix.cl` |
| `GOFIX_ADMIN_PASSWORD` | Contraseña del admin inicial | `Admin123!` |
| `GOFIX_CORS_ORIGINS` | Orígenes CORS permitidos | `http://localhost:4200,http://localhost` |
| `MYSQL_ROOT_PASSWORD` | Contraseña root MySQL | `root` |
| `MYSQL_DATABASE` | Nombre de la BD | `gofix` |
| `MYSQL_USER` / `MYSQL_PASSWORD` | Usuario de la BD | `gofix` / `gofix` |
| `FRONTEND_PORT` | Puerto de la app web | `4200` |
| `BACKEND_PORT` | Puerto del API | `8080` |
| `MYSQL_PORT` | Puerto MySQL expuesto | `3306` |

---

## Arquitectura Docker

```
Browser / App móvil
        │
        ▼
frontend:4200 (nginx)
        ├── /api/*  → backend:8080
        └── /ws/*   → backend:8080 (WebSocket STOMP)
                │
                ▼
           mysql:3306
```

---

## Desarrollo local (sin Docker completo)

### Solo MySQL en Docker

```bash
docker compose up -d mysql
```

### Backend

```bash
cd backend
mvn spring-boot:run
```

### Frontend web

```bash
cd frontend
npm install
npm start
```

App en: http://localhost:4200

---

## App móvil Android

1. Levanta el backend (Docker o local) accesible en la red WiFi.
2. Edita `frontend/src/environments/environment.mobile.ts`:
   - **Celular físico:** IP de tu PC (`ipconfig` / `ifconfig`).
   - **Emulador:** `http://10.0.2.2:8080/api`.
3. Sincroniza e instala:

```bash
cd frontend
npm install
npm run android:sync
```

Abre el proyecto en Android Studio (`frontend/android`) y ejecuta en dispositivo o emulador.

La app incluye splash de carga (4 s), chat en tiempo real y notificaciones con banner.

---

## Funcionalidades implementadas

| Módulo | Estado |
|--------|--------|
| Registro e inicio de sesión (JWT) | ✅ |
| Catálogo y CRUD admin de servicios | ✅ |
| Agendamiento de reparaciones | ✅ |
| Seguimiento de estados (timeline) | ✅ |
| Chatbot por reglas | ✅ |
| Chat en tiempo real cliente ↔ técnico | ✅ |
| App móvil Android (cliente) | ✅ |
| Panel admin (web) | ✅ |

**Fuera de alcance:** recuperación de contraseña por correo, pasarelas de pago, notificaciones push nativas, iOS.

---

## Documentación adicional

| Documento | Contenido |
|-----------|-----------|
| [docs/CHAT-Y-CHATBOT.md](docs/CHAT-Y-CHATBOT.md) | Chat en tiempo real y chatbot: arquitectura, endpoints, reglas |
| Swagger | http://localhost:8080/swagger-ui.html |

---

## API — resumen de endpoints

### Autenticación
| Método | Ruta | Descripción |
|--------|------|-------------|
| POST | `/api/auth/register` | Registro cliente |
| POST | `/api/auth/login` | Inicio de sesión (JWT 24h) |

### Servicios
| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/api/services` | Catálogo público |
| GET/POST/PUT/DELETE | `/api/admin/services` | CRUD admin |

### Reservas
| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/api/reservations/availability` | Horarios disponibles |
| POST | `/api/reservations` | Crear reserva |
| GET | `/api/reservations/my` | Mis reservas |
| GET | `/api/reservations/{id}/tracking` | Seguimiento |
| GET | `/api/admin/reservations` | Listar (filtros: `status`, `search`) |

### Chat y chatbot
| Método | Ruta | Descripción |
|--------|------|-------------|
| GET/POST | `/api/chat/reservations/{id}/messages` | Historial / enviar |
| POST | `/api/chatbot/message` | Mensaje al chatbot |
| WS | `/ws/chat` (web) / `/ws/chat-native` (móvil) | Tiempo real STOMP |

---

## Flujo de estados de reparación

`PENDIENTE` → `RECEPCIONADO` → `EN_DIAGNOSTICO` → (`ESPERANDO_REPUESTOS`) → `EN_REPARACION` → `LISTO_PARA_RETIRO` → `ENTREGADO`

Estado terminal alternativo: `RECHAZADA`

---

## Licencia

Proyecto académico / equipo GOFIX.
