package cl.sanmarcos.notificaciones.service;

import cl.sanmarcos.notificaciones.security.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Corre todos los días (por defecto 08:00, hora de Santiago) y genera los avisos sin intervención humana. */
@Component
public class GeneracionProgramada {

    private static final Logger log = LoggerFactory.getLogger(GeneracionProgramada.class);

    private final NotificacionService service;
    private final JwtService jwt;
    private final boolean habilitada;

    public GeneracionProgramada(NotificacionService service, JwtService jwt,
                                @Value("${app.notificaciones.programada:true}") boolean habilitada) {
        this.service = service;
        this.jwt = jwt;
        this.habilitada = habilitada;
    }

    @Scheduled(cron = "${app.notificaciones.cron:0 0 8 * * *}", zone = "America/Santiago")
    public void ejecutar() {
        if (!habilitada) return;
        try {
            service.generar(jwt.emitirTokenDeServicio());
        } catch (Exception e) {
            log.warn("La generación programada de notificaciones falló: {}", e.getMessage());
        }
    }
}
