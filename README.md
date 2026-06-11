# GOFIX

Plataforma web y móvil para la gestión de reparaciones de celulares.

**Slogan:** Reparamos, conectamos y solucionamos.

## Estructura del proyecto

```
GOFIX/
├── backend/          # API REST + WebSocket (Spring Boot 3, Java 21)
├── frontend/         # App web y móvil (Angular 20 + Ionic + Capacitor)
├── docker/           # Scripts de inicialización
├── docker-compose.yml
└── docs/             # Documentación del proyecto (ERS, reglas)
```

## Stack tecnológico

| Capa | Tecnología |
|------|------------|
| Backend | Java 21, Spring Boot 3, Spring Security, JWT, JPA, WebSocket |
| Base de datos | MySQL 8 |
| Frontend | Angular 20, Ionic 8, Capacitor |
| Móvil | Android 10+ |

## Requisitos previos

**Opción recomendada (Docker):**
- Docker Desktop

**Opción local (desarrollo):**
- JDK 21+, Maven 3.9+, Node.js 20+

## Inicio rápido con Docker (recomendado)

Un solo comando levanta MySQL, backend, frontend y MailHog:

```powershell
# Windows
.\docker-up.ps1
```

```bash
# Linux / macOS
chmod +x docker-up.sh
./docker-up.sh
```

| Servicio | URL |
|----------|-----|
| App web | http://localhost:4200 |
| API | http://localhost:8080/api/health |
| Swagger | http://localhost:8080/swagger-ui.html |
| MailHog (correos de prueba) | http://localhost:8025 |
| MySQL | localhost:3306 |

**Admin por defecto:** `admin@gofix.cl` / `Admin123!`

Comandos útiles:

```bash
docker compose up -d --build    # Primera vez o tras cambios de código
docker compose up -d            # Reinicio rápido sin rebuild
docker compose logs -f backend  # Ver logs del backend
docker compose down             # Detener todo
docker compose down -v          # Detener y borrar datos MySQL
```

Variables opcionales: copia `.env.example` a `.env` y personaliza.

> **CPU antigua:** si MySQL falla con `CPU does not support x86-64-v2`, el proyecto ya usa `mysql:8.0.36-debian`. Ejecuta `docker compose down -v` antes de volver a levantar.

## Inicio local (sin Docker)

### 1. Base de datos

```bash
docker compose up -d mysql
```

### 2. Backend

```bash
cd backend
mvn spring-boot:run
```

API disponible en: `http://localhost:8080`  
Swagger UI: `http://localhost:8080/swagger-ui.html`  
Health check: `http://localhost:8080/api/health`

### 3. Frontend

```bash
cd frontend
npm install
npm start
```

App disponible en: `http://localhost:4200`

## Variables de entorno (backend)

| Variable | Descripción | Default |
|----------|-------------|---------|
| `GOFIX_JWT_SECRET` | Clave secreta JWT (mín. 32 caracteres) | valor de desarrollo |
| `GOFIX_CORS_ORIGINS` | Orígenes permitidos CORS | `http://localhost:4200,http://localhost:8100` |
| `DATABASE_URL` | URL JDBC (perfil prod) | — |
| `DATABASE_USERNAME` | Usuario BD (perfil prod) | — |
| `DATABASE_PASSWORD` | Contraseña BD (perfil prod) | — |

## Arquitectura Docker

```
Browser → frontend:4200 (nginx)
              ├── /api/*  → backend:8080
              └── /ws/*   → backend:8080 (WebSocket)
backend → mysql:3306
backend → mailhog:1025 (correos de recuperación)
```

## Próximos pasos de desarrollo

1. ~~Módulo de autenticación (RF-01, RF-02, RF-03)~~ ✅
2. ~~Catálogo de servicios (RF-04, RF-05)~~ ✅
3. ~~Agendamiento de reparaciones (RF-06, RF-07)~~ ✅
4. Seguimiento de estados (RF-08, RF-09)
5. Chatbot por reglas (RF-10, RF-11)
6. Chat en tiempo real (RF-12, RF-13)

## Autenticación (Fase 2)

### Endpoints

| Método | Ruta | Descripción |
|--------|------|-------------|
| POST | `/api/auth/register` | Registro de cliente |
| POST | `/api/auth/login` | Inicio de sesión (JWT 24h) |
| POST | `/api/auth/forgot-password` | Solicitar recuperación |
| POST | `/api/auth/reset-password` | Restablecer contraseña |

### Usuario admin por defecto

| Campo | Valor |
|-------|-------|
| Email | `admin@gofix.cl` |
| Contraseña | `Admin123!` |

### Rutas frontend

- `/auth/login` — Iniciar sesión
- `/auth/register` — Registro
- `/auth/forgot-password` — Recuperar contraseña
- `/auth/reset-password?token=...` — Nueva contraseña

## Catálogo de servicios (Fase 3)

### Endpoints públicos

| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/api/services` | Lista servicios activos |
| GET | `/api/services/{id}` | Detalle de servicio activo |

### Endpoints admin

| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/api/admin/services` | Lista todos los servicios |
| POST | `/api/admin/services` | Crear servicio |
| PUT | `/api/admin/services/{id}` | Editar servicio |
| DELETE | `/api/admin/services/{id}` | Deshabilitar servicio |

### Rutas frontend

- `/services` — Catálogo público
- `/admin/services` — Panel CRUD (solo ADMIN)

## Agendamiento de reparaciones (Fase 4)

### Endpoints cliente (autenticado)

| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/api/reservations/availability?date=` | Horarios disponibles |
| POST | `/api/reservations` | Crear reserva |
| GET | `/api/reservations/my` | Mis reservas |

### Endpoints admin

| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/api/admin/reservations` | Listar con filtros |
| PUT | `/api/admin/reservations/{id}/accept` | Aceptar reserva |
| PUT | `/api/admin/reservations/{id}/reject` | Rechazar reserva |
| PUT | `/api/admin/reservations/{id}/status` | Actualizar estado |

### Rutas frontend

- `/reservations/book` — Agendar (5 pasos)
- `/reservations/my` — Mis reparaciones
- `/admin/reservations` — Gestión admin
"# GOFIX" 
