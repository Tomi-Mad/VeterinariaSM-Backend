package cl.sanmarcos.atenciones.dto;

import cl.sanmarcos.atenciones.model.Atencion;
import cl.sanmarcos.atenciones.model.TipoAtencion;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record AtencionResponse(
        Long id,
        Long citaId,
        Long mascotaId,
        String mascotaNombre,
        Long duenoId,
        Long veterinarioId,
        String veterinarioEmail,
        TipoAtencion tipo,
        LocalDate fecha,
        String observaciones,
        BigDecimal pesoKg,
        LocalDateTime creadoEn
) {
    public static AtencionResponse desde(Atencion a) {
        return new AtencionResponse(a.getId(), a.getCitaId(), a.getMascotaId(), a.getMascotaNombre(),
                a.getDuenoId(), a.getVeterinarioId(), a.getVeterinarioEmail(), a.getTipo(), a.getFecha(),
                a.getObservaciones(), a.getPesoKg(), a.getCreadoEn());
    }
}
