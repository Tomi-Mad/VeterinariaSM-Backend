# ms-reportes (puerto 8086, BD `vet_reportes`)

Reporte consolidado de la clínica por período ("reportes de atenciones por período" del caso de estudio). No accede a las bases de otros servicios: **combina los reportes** de ms-pacientes, ms-citas y ms-atenciones por REST con el token del usuario.

- **Degradación elegante:** si un servicio fuente no responde, igual entrega 200 con el resto y una advertencia.
- **Snapshots:** se puede guardar el consolidado congelado (JSON) en su propia base, para el cierre de mes.

## Endpoints (Administrador y Recepcionista)
| Método | Ruta | Descripción |
|---|---|---|
| GET | /api/reportes/consolidado?desde&hasta | Resumen + secciones pacientes / citas / atenciones (por defecto, últimos 30 días) |
| POST | /api/reportes/snapshots | `{titulo, desde, hasta}` genera y guarda |
| GET | /api/reportes/snapshots | Lista los guardados |
| GET | /api/reportes/snapshots/{id} | Detalle con todo el contenido |
| DELETE | /api/reportes/snapshots/{id} | Solo Administrador |

Variables: `DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`, `CORS_ORIGINS`, `PACIENTES_URL`, `CITAS_URL`, `ATENCIONES_URL`.
Swagger: http://localhost:8086/swagger-ui.html
