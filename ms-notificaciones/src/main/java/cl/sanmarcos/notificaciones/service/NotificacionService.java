package cl.sanmarcos.notificaciones.service;

import cl.sanmarcos.notificaciones.client.CitasClient;
import cl.sanmarcos.notificaciones.client.PacientesClient;
import cl.sanmarcos.notificaciones.dto.GeneracionResponse;
import cl.sanmarcos.notificaciones.dto.NotificacionResponse;
import cl.sanmarcos.notificaciones.exception.ApiException;
import cl.sanmarcos.notificaciones.model.Notificacion;
import cl.sanmarcos.notificaciones.model.TipoNotificacion;
import cl.sanmarcos.notificaciones.repository.NotificacionRepository;
import cl.sanmarcos.notificaciones.security.UsuarioAutenticado;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class NotificacionService {

    private static final Logger log = LoggerFactory.getLogger(NotificacionService.class);
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final NotificacionRepository repo;
    private final CitasClient citas;
    private final PacientesClient pacientes;
    private final int diasVacuna;

    public NotificacionService(NotificacionRepository repo, CitasClient citas, PacientesClient pacientes,
                               @Value("${app.notificaciones.dias-vacuna:30}") int diasVacuna) {
        this.repo = repo;
        this.citas = citas;
        this.pacientes = pacientes;
        this.diasVacuna = diasVacuna;
    }

    /**
     * Genera los avisos pendientes: recordatorio de las citas confirmadas de mañana y
     * vacunas cuya próxima dosis vence dentro de los próximos días. Es idempotente (clave única).
     * El "correo" al dueño se simula con una línea de log.
     */
    @Transactional
    public GeneracionResponse generar(String token) {
        int citasNuevas = 0, vacunasNuevas = 0, duplicados = 0;
        List<String> advertencias = new ArrayList<>();

        try {
            LocalDate manana = LocalDate.now().plusDays(1);
            for (CitasClient.CitaInfo c : citas.confirmadasDelDia(manana, token)) {
                String clave = "CITA:" + c.id() + ":" + c.fecha();
                if (repo.existsByClave(clave)) { duplicados++; continue; }
                crear(new Notificacion(c.duenoId(), TipoNotificacion.RECORDATORIO_CITA,
                        "Recordatorio de cita para " + c.mascotaNombre(),
                        "Mañana " + c.fecha().format(FMT) + " a las " + c.hora() + " tienes cita para "
                                + c.mascotaNombre() + " (" + c.motivo() + "). Si no puedes asistir, cancélala con anticipación.",
                        c.id(), clave));
                citasNuevas++;
            }
        } catch (ApiException e) {
            advertencias.add("Citas: " + e.getMessage());
        }

        try {
            Map<Long, Long> duenoPorMascota = new HashMap<>();
            for (PacientesClient.VacunaInfo v : pacientes.vacunasPorVencer(diasVacuna, token)) {
                String clave = "VACUNA:" + v.id() + ":" + v.fechaProximaDosis();
                if (repo.existsByClave(clave)) { duplicados++; continue; }
                Long duenoId = duenoPorMascota.computeIfAbsent(v.mascotaId(), id -> {
                    PacientesClient.MascotaInfo m = pacientes.obtenerMascota(id, token);
                    return m == null ? -1L : m.duenoId();
                });
                if (duenoId == null || duenoId < 0) {
                    advertencias.add("No se pudo determinar el dueño de la mascota " + v.mascotaNombre());
                    continue;
                }
                crear(new Notificacion(duenoId, TipoNotificacion.VACUNA_POR_VENCER,
                        "Vacuna por vencer: " + v.mascotaNombre(),
                        "La vacuna " + v.nombre() + " de " + v.mascotaNombre() + " vence el "
                                + v.fechaProximaDosis().format(FMT) + ". Agenda una cita para renovarla.",
                        v.id(), clave));
                vacunasNuevas++;
            }
        } catch (ApiException e) {
            advertencias.add("Vacunas: " + e.getMessage());
        }

        log.info("Notificaciones generadas: {} recordatorios de cita, {} vacunas por vencer, {} duplicados omitidos",
                citasNuevas, vacunasNuevas, duplicados);
        return new GeneracionResponse(citasNuevas, vacunasNuevas, duplicados, advertencias);
    }

    private void crear(Notificacion n) {
        repo.save(n);
        // Canal de correo simulado (en producción aquí iría el envío real).
        log.info("[CORREO SIMULADO] a dueño #{} -> {}", n.getDuenoId(), n.getTitulo());
    }

    @Transactional(readOnly = true)
    public List<NotificacionResponse> listar(UsuarioAutenticado user, Long duenoId) {
        List<Notificacion> lista;
        if (user.esDueno()) {
            lista = repo.findByDuenoIdOrderByCreadaEnDesc(user.id());
        } else if (duenoId != null) {
            lista = repo.findByDuenoIdOrderByCreadaEnDesc(duenoId);
        } else {
            lista = repo.findAllByOrderByCreadaEnDesc();
        }
        return lista.stream().map(NotificacionResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public long cantidadNoLeidas(UsuarioAutenticado user) {
        return repo.countByDuenoIdAndLeidaFalse(user.id());
    }

    @Transactional
    public NotificacionResponse marcarLeida(Long id, UsuarioAutenticado user) {
        Notificacion n = repo.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Notificación no encontrada"));
        // Un dueño solo toca las suyas; se responde 404 para no revelar que existe.
        if (user.esDueno() && !n.getDuenoId().equals(user.id())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Notificación no encontrada");
        }
        n.setLeida(true);
        return NotificacionResponse.desde(repo.save(n));
    }

    @Transactional
    public int marcarTodasLeidas(UsuarioAutenticado user) {
        return repo.marcarTodasLeidas(user.id());
    }
}
