package cl.sanmarcos.atenciones.dto;

import java.time.LocalDate;
import java.util.Map;

/** Producción de la clínica en un período: cuántos servicios se prestaron, de qué tipo y por quién. */
public record ReporteAtencionesResponse(
        LocalDate desde,
        LocalDate hasta,
        long totalAtenciones,
        long conCita,
        long sinCita,
        Map<String, Long> porTipo,
        Map<String, Long> porVeterinario
) {}
