package cl.sanmarcos.reportes.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Reporte único de la clínica para un período. Si algún microservicio fuente no responde, su sección
 * viene en null, sus cifras del resumen en null y se agrega un texto en "advertencias" (degradación elegante).
 */
public record ConsolidadoResponse(
        LocalDate desde, LocalDate hasta, LocalDateTime generadoEn,
        Resumen resumen,
        Map<String, Object> pacientes,
        Map<String, Object> citas,
        Map<String, Object> atenciones,
        List<String> advertencias
) {
    public record Resumen(
            Long pacientesNuevos,
            Long consultasClinicas,
            Long citasTotales,
            Double tasaInasistenciaPorcentaje,
            Long atencionesRegistradas
    ) {}
}
