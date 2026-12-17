# ms-atenciones – Veterinaria San Marcos

Microservicio de **servicios prestados**: registra qué hizo la clínica por cada mascota (consulta general, vacunación,
cirugía menor, desparasitación, control de peso), quién lo hizo y cuándo. Spring Boot 3.3 / Java 21 / MySQL,
puerto **8084**, base `vet_atenciones`.

## ¿Por qué es un servicio aparte?
- **ms-pacientes** guarda el *detalle clínico* de cada mascota (diagnóstico, vacunas con lote y próxima dosis, recetas, exámenes).
- **ms-citas** gestiona la *agenda* (solicitud, confirmación, estados).
- **ms-atenciones** registra el *servicio efectivamente prestado* y **cierra el ciclo de la cita**: es el dato que alimenta los
  reportes de producción de la clínica (el caso pide "reportes de atenciones por período").

## Dependencias entre servicios (REST, reenviando el JWT del usuario)
```
Veterinario registra atención ──> ms-atenciones ──GET /api/citas/{id}────────> ms-citas     (cita existe y está CONFIRMADA)
                                       │         ──GET /api/mascotas/{id}────> ms-pacientes (mascota existe, activa; de ahí sale el dueño)
                                       │         ──guarda la atención en su BD
                                       └─────────PATCH /api/citas/{id}/atender──> ms-citas   (la cita pasa a ATENDIDA)
```
El `PATCH` va después de guardar y dentro de la misma transacción: si ms-citas falla, se revierte el guardado.
Si el paciente llegó **sin cita**, se indica `mascotaId` y no se toca ms-citas.

## Endpoints
| Método | Ruta | Quién |
|---|---|---|
| POST | /api/atenciones | Veterinario · Administrador |
| GET | /api/atenciones (?tipo= ?mascotaId= ?fecha=) | Personal: todas · Dueño: solo las de sus mascotas |
| GET | /api/atenciones/{id} | Personal · Dueño (solo suya) |
| GET | /api/atenciones/reporte?desde=&hasta= | Administrador · Recepcionista · Veterinario |
| PUT | /api/atenciones/{id} | Veterinario · Administrador (corrige tipo, fecha, observaciones, peso) |
| DELETE | /api/atenciones/{id} | Administrador |

Ejemplo (atención de una cita):
```json
{ "citaId": 1, "tipo": "VACUNACION", "observaciones": "Antirrábica, sin reacción adversa" }
```
Ejemplo (llegó sin cita, control de peso):
```json
{ "mascotaId": 1, "tipo": "CONTROL_PESO", "pesoKg": 12.4 }
```

## Reglas de negocio
- Con `citaId`: la cita debe existir y estar **CONFIRMADA**; solo puede tener **una** atención (409 si ya existe).
- Sin `citaId` se exige `mascotaId` (paciente sin cita). La mascota debe existir y estar activa.
- `CONTROL_PESO` exige `pesoKg` (0,1 a 200 kg). La fecha no puede ser futura (por defecto, hoy).
- El dueño solo ve las atenciones de sus propias mascotas.
- El reporte entrega total, atenciones con cita / sin cita, por tipo y por veterinario.

## Cómo correrlo
1. XAMPP → MySQL. 2. Levantar ms-usuarios, ms-pacientes y ms-citas. 3. `mvn spring-boot:run` aquí.
4. Swagger: http://localhost:8084/swagger-ui.html
Si la base `vet_atenciones` viene de una versión anterior, bórrala en phpMyAdmin antes de arrancar (cambió el modelo).
