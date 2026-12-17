package cl.sanmarcos.reportes.dto;

import cl.sanmarcos.reportes.model.ReporteSnapshot;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record SnapshotResumen(Long id, String titulo, LocalDate desde, LocalDate hasta,
                              String creadoPor, LocalDateTime creadoEn) {
    public static SnapshotResumen desde(ReporteSnapshot s) {
        return new SnapshotResumen(s.getId(), s.getTitulo(), s.getDesde(), s.getHasta(), s.getCreadoPor(), s.getCreadoEn());
    }
}
