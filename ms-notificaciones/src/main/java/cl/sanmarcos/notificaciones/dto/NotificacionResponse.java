package cl.sanmarcos.notificaciones.dto;

import cl.sanmarcos.notificaciones.model.Notificacion;
import cl.sanmarcos.notificaciones.model.TipoNotificacion;

import java.time.LocalDateTime;

public record NotificacionResponse(
        Long id, Long duenoId, TipoNotificacion tipo, String titulo, String mensaje,
        Long referenciaId, boolean leida, LocalDateTime creadaEn
) {
    public static NotificacionResponse desde(Notificacion n) {
        return new NotificacionResponse(n.getId(), n.getDuenoId(), n.getTipo(), n.getTitulo(), n.getMensaje(),
                n.getReferenciaId(), n.isLeida(), n.getCreadaEn());
    }
}
