# Veterinaria San Marcos – Backend

Backend en **microservicios Spring Boot** (Java 21, Maven, MySQL, JWT, Swagger, Docker).
Cada microservicio es independiente, tiene su propio `application.properties`, su propia base de datos y responde siempre JSON (incluidos los errores).

| Microservicio | Puerto | Base de datos | Responsabilidad |
|---|---|---|---|
| ms-usuarios | 8081 | vet_usuarios | Registro, login, JWT (access + refresh), roles y panel de administración |
| ms-pacientes | 8082 | vet_pacientes | Mascotas, ficha clínica (consultas), vacunas, recetas, exámenes y reportes |
| ms-citas | 8083 | vet_citas | Solicitud de citas: solicitar → confirmar / proponer horario → aceptar / cancelar |
| ms-atenciones | 8084 | vet_atenciones | Registro del servicio prestado; al registrarlo cierra la cita como ATENDIDA. Reporte de producción |
| ms-notificaciones | 8085 | vet_notificaciones | Recordatorios de citas (20 % de inasistencia) y avisos de vacunas por vencer; bandeja del dueño |
| ms-reportes | 8086 | vet_reportes | Reporte consolidado por período (pacientes + citas + atenciones) y reportes guardados |

## Seguridad (RBAC)
Roles: `ADMINISTRADOR`, `RECEPCIONISTA`, `VETERINARIO`, `DUENO`.
- ms-usuarios emite el JWT; el resto de los servicios lo validan con el **mismo `JWT_SECRET`**.
- El registro público siempre crea `DUENO`; el personal lo crea el administrador.
- Un dueño solo accede a sus propias mascotas, fichas y citas.
- Comunicación entre servicios por REST, **reenviando el token del usuario** (así cada servicio aplica sus propias reglas):
  - ms-citas → ms-pacientes (valida la mascota)
  - ms-atenciones → ms-pacientes (mascota) y ms-citas (valida la cita y la marca ATENDIDA)
  - ms-notificaciones → ms-citas y ms-pacientes (qué avisar). Su tarea diaria automática usa un token interno de 5 min (rol ADMINISTRADOR)
  - ms-reportes → ms-pacientes, ms-citas y ms-atenciones (solo combina sus reportes; si uno cae, entrega el resto con una advertencia)

## Cómo levantarlo (desarrollo, con XAMPP)
1. Iniciar MySQL en XAMPP (las bases se crean solas).
2. En cada carpeta, en este orden: `mvn spring-boot:run` → `ms-usuarios`, `ms-pacientes`, `ms-citas`, `ms-atenciones`, `ms-notificaciones`, `ms-reportes`.
   Si tenías una base `vet_atenciones` de una versión anterior, bórrala en phpMyAdmin antes de arrancar ms-atenciones.
3. Swagger: http://localhost:8081/swagger-ui.html · :8082 · :8083 · :8084 · :8085 · :8086
4. Admin inicial: `admin@sanmarcos.cl` / `Admin12345` (cambiar en producción con `ADMIN_PASSWORD`).

## Con Docker
`docker compose up --build` (usa MySQL propio en el puerto 3307). Variables: `DB_PASSWORD`, `JWT_SECRET`, `ADMIN_PASSWORD`, `CORS_ORIGINS`.

## Más información
- `docs/PRUEBAS.md`: guía paso a paso para probar todo.
- Cada microservicio tiene su propio README con la tabla de endpoints.
