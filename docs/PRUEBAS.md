# Guía de pruebas (Swagger o Postman)

Antes: XAMPP con MySQL encendido y los 6 microservicios corriendo (8081 a 8086).
Para usar el token en Swagger: botón **Authorize** → pegar solo el `accessToken`.

## 1. Seguridad y roles (ms-usuarios, 8081)
1. `POST /api/auth/login` con `admin@sanmarcos.cl` / `Admin12345` → guardar `accessToken` (ADMIN).
2. `POST /api/usuarios` (con token admin) → crear una recepcionista (`rol: RECEPCIONISTA`) y un veterinario (`rol: VETERINARIO`). Usar RUT válidos, ej. `12345678-5`, `11111111-1`, `7654321-6`.
3. `POST /api/auth/registro` (sin token) → registrar un dueño. Verificar que `rol` sea `DUENO`.
4. Con el token del dueño: `GET /api/usuarios` → debe dar **403**. Sin token → **401**.
5. `POST /api/auth/refresh` con el `refreshToken` → entrega tokens nuevos.
6. `DELETE /api/usuarios/{id}` (desactivar) y luego intentar login con ese usuario → **403**.

## 2. Pacientes (ms-pacientes, 8082)
1. Token de recepcionista: `GET http://localhost:8081/api/usuarios/duenos` → ver el `id` del dueño.
2. `POST /api/mascotas` con `duenoId` → crea la mascota.
3. Token de veterinario: `POST /api/mascotas/{id}/consultas`, `/vacunas` (con `fechaProximaDosis` en ~10 días), `/recetas`, `/examenes`.
4. Token de recepcionista: intentar `POST /api/mascotas/{id}/consultas` → **403** (solo veterinario/admin).
5. Token del dueño: `GET /api/mascotas` → solo las suyas; `GET /api/mascotas/{id de otro}` → **403**; `GET /api/vacunas/por-vencer` → aviso de la vacuna.
6. Token de recepcionista/admin: `GET /api/reportes/resumen`.

## 3. Citas (ms-citas, 8083)
1. Token dueño: `GET /api/citas/disponibilidad?fecha=<día hábil futuro>`.
2. Token dueño: `POST /api/citas` `{mascotaId, fecha, hora:"10:00", motivo}` → estado **PENDIENTE**.
3. Token recepcionista: `PATCH /api/citas/{id}/confirmar` → **CONFIRMADA**. O `proponer-horario` → **HORARIO_PROPUESTO**, y con token dueño `aceptar-horario`.
4. Errores esperados: hora fuera de horario (400), domingo (400), mascota ya con cita ese día (409), mascota de otro dueño (403), 4.º cita en el mismo bloque (409).
5. `GET /api/citas/reporte` (recepcionista/admin).

## 4. Atenciones (ms-atenciones, 8084)
1. Dejar una cita en estado **CONFIRMADA** (sección 3).
2. Token veterinario: `POST /api/atenciones` `{citaId, mascotaId, tipo:"CONSULTA_GENERAL", fecha:<hoy>, observaciones, pesoKg}` → 201.
3. `GET /api/citas/{id}` (ms-citas) → ahora está **ATENDIDA** (la atención la cerró).
4. Repetir el mismo POST con ese `citaId` → **409** (cita ya atendida).
5. Con una cita **PENDIENTE**: POST con su `citaId` → **409** (debe estar confirmada).
6. Atención sin cita (paciente sin hora): POST solo con `mascotaId` → 201.
7. `tipo:"CONTROL_PESO"` sin `pesoKg` → **400**.
8. Recepcionista: `POST /api/atenciones` → **403**. Dueño: `GET /api/atenciones` → solo las de sus mascotas.
9. `GET /api/atenciones/reporte` (recepcionista/admin/veterinario) → totales por tipo, por veterinario, con/sin cita. Dueño → **403**.
10. `DELETE /api/atenciones/{id}`: solo Administrador (veterinario → 403).

## 5. Notificaciones (ms-notificaciones, 8085)
1. Preparar: una cita **CONFIRMADA para mañana** del dueño de prueba y una vacuna con `fechaProximaDosis` dentro de 30 días.
2. Token recepcionista/admin: `POST /api/notificaciones/generar` → `{recordatoriosCitaNuevos:1, vacunasPorVencerNuevas:1, ...}`.
3. Repetir el POST → ahora `omitidosPorDuplicado:2` y 0 nuevos (no duplica).
4. Token dueño: `GET /api/notificaciones` → ve sus avisos; `GET /api/notificaciones/no-leidas/cantidad` → `{cantidad:2}`.
5. `PATCH /api/notificaciones/{id}/leida` → `leida:true`; `PATCH /api/notificaciones/leer-todas`.
6. Token dueño: `POST /api/notificaciones/generar` → **403**. El dueño no ve avisos de otros.
7. En la consola de ms-notificaciones aparece `[CORREO SIMULADO]` por cada aviso. La tarea automática corre todos los días a las 08:00 (`NOTIF_CRON` para cambiarlo).

## 6. Reportes (ms-reportes, 8086)
1. Token admin/recepcionista: `GET /api/reportes/consolidado` → resumen + secciones pacientes, citas y atenciones.
2. Con `?desde=2026-01-01&hasta=2026-12-31` → mismo reporte para ese período.
3. Apagar ms-atenciones y repetir → responde 200 igual, con `atenciones:null` y un texto en `advertencias` (degradación elegante).
4. `POST /api/reportes/snapshots` `{titulo:"Cierre diciembre", desde, hasta}` → 201; `GET /api/reportes/snapshots` y `/{id}`.
5. `DELETE /api/reportes/snapshots/{id}`: solo Administrador (recepcionista → 403).
6. Veterinario o dueño en `/consolidado` → **403**.

## 7. Verificar en XAMPP (phpMyAdmin)
Deben existir las bases `vet_usuarios`, `vet_pacientes`, `vet_citas`, `vet_atenciones`, `vet_notificaciones` y `vet_reportes`.
Las contraseñas en `usuarios.password` deben verse como hash (`$2a$10$...`), nunca en texto plano.

## 8. Docker (opcional, para AWS)
`docker compose up --build` en la raíz (MySQL queda en el puerto 3307 para no chocar con XAMPP).
