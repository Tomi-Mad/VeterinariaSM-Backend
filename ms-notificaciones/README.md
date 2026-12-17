# ms-notificaciones (puerto 8085, BD `vet_notificaciones`)

Avisos para los dueños: **recordatorio de citas confirmadas para mañana** (el caso de estudio parte de ~20 % de inasistencia) y **vacunas por vencer** (próxima dosis dentro de 30 días).

## Cómo funciona
- `POST /api/notificaciones/generar` consulta a ms-citas y ms-pacientes con el token de quien lo pide y crea los avisos.
- Una tarea programada hace lo mismo todos los días a las 08:00 con un token interno de 5 minutos (rol ADMINISTRADOR, firmado con el mismo `JWT_SECRET`).
- Es **idempotente**: cada aviso tiene una clave única (ej. `CITA:12:2026-12-17`), así que generar dos veces no duplica.
- El canal de correo está **simulado** (línea de log `[CORREO SIMULADO]`).

## Endpoints
| Método | Ruta | Quién |
|---|---|---|
| POST | /api/notificaciones/generar | Administrador, Recepcionista |
| GET | /api/notificaciones (?duenoId) | Autenticado: el dueño ve solo las suyas; el personal ve todas |
| GET | /api/notificaciones/no-leidas/cantidad | Autenticado |
| PATCH | /api/notificaciones/{id}/leida | Autenticado (dueño solo las suyas) |
| PATCH | /api/notificaciones/leer-todas | Autenticado |

Variables: `DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`, `CORS_ORIGINS`, `CITAS_URL`, `PACIENTES_URL`, `NOTIF_PROGRAMADA` (true/false), `NOTIF_CRON`, `NOTIF_DIAS_VACUNA`.
Swagger: http://localhost:8085/swagger-ui.html
