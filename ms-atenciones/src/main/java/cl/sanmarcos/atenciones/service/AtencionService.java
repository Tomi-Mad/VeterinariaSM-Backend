package cl.sanmarcos.atenciones.service;

import cl.sanmarcos.atenciones.client.CitasClient;
import cl.sanmarcos.atenciones.client.PacientesClient;
import cl.sanmarcos.atenciones.dto.AtencionRequest;
import cl.sanmarcos.atenciones.dto.AtencionResponse;
import cl.sanmarcos.atenciones.dto.ReporteAtencionesResponse;
import cl.sanmarcos.atenciones.exception.ApiException;
import cl.sanmarcos.atenciones.model.Atencion;
import cl.sanmarcos.atenciones.model.TipoAtencion;
import cl.sanmarcos.atenciones.repository.AtencionRepository;
import cl.sanmarcos.atenciones.security.UsuarioAutenticado;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class AtencionService {

    private final AtencionRepository repo;
    private final PacientesClient pacientes;
    private final CitasClient citas;

    public AtencionService(AtencionRepository repo, PacientesClient pacientes, CitasClient citas) {
        this.repo = repo;
        this.pacientes = pacientes;
        this.citas = citas;
    }

    // ------------------------------------------------------------------ consultas

    public List<AtencionResponse> listar(UsuarioAutenticado user, TipoAtencion tipo, Long mascotaId, LocalDate fecha) {
        List<Atencion> base = user.esDueno()
                ? repo.findByDuenoIdOrderByFechaDescCreadoEnDesc(user.id())
                : repo.findAllByOrderByFechaDescCreadoEnDesc();

        return base.stream()
                .filter(a -> tipo == null || a.getTipo() == tipo)
                .filter(a -> mascotaId == null || a.getMascotaId().equals(mascotaId))
                .filter(a -> fecha == null || a.getFecha().equals(fecha))
                .map(AtencionResponse::desde)
                .toList();
    }

    public AtencionResponse obtener(Long id, UsuarioAutenticado user) {
        return AtencionResponse.desde(cargarConAcceso(id, user));
    }

    // ------------------------------------------------------------------ escritura (Veterinario / Administrador)

    /**
     * Registra una atención. Si viene de una cita:
     *  1) se valida en ms-citas que exista y esté CONFIRMADA,
     *  2) se obtiene la mascota desde ms-pacientes (existe, está activa, y de ahí sale su dueño),
     *  3) se guarda la atención, y
     *  4) se marca la cita como ATENDIDA en ms-citas.
     * El paso 4 va después de guardar y dentro de la misma transacción: si ms-citas falla, se revierte el guardado,
     * así no queda una atención registrada con su cita todavía "CONFIRMADA".
     */
    @Transactional
    public AtencionResponse crear(AtencionRequest req, UsuarioAutenticado user) {
        validarCampos(req);

        Long mascotaId;
        if (req.citaId() != null) {
            if (repo.existsByCitaId(req.citaId())) {
                throw new ApiException(HttpStatus.CONFLICT, "Ya existe una atención registrada para esta cita");
            }
            CitasClient.CitaInfo cita = citas.obtenerCita(req.citaId(), user.token());
            if (!"CONFIRMADA".equals(cita.estado())) {
                throw new ApiException(HttpStatus.CONFLICT,
                        "Solo se puede registrar la atención de una cita CONFIRMADA (estado actual: " + cita.estado() + ")");
            }
            if (req.mascotaId() != null && !req.mascotaId().equals(cita.mascotaId())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "La mascota indicada no corresponde a la cita");
            }
            mascotaId = cita.mascotaId();
        } else {
            mascotaId = req.mascotaId();
        }

        PacientesClient.MascotaInfo mascota = pacientes.obtenerMascota(mascotaId, user.token());
        if (!mascota.activo()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No se puede registrar una atención para una mascota inactiva");
        }

        Atencion a = new Atencion();
        a.setCitaId(req.citaId());
        a.setMascotaId(mascota.id());
        a.setMascotaNombre(mascota.nombre());
        a.setDuenoId(mascota.duenoId());
        a.setVeterinarioId(user.id());
        a.setVeterinarioEmail(user.email());
        aplicarCampos(a, req);

        // saveAndFlush: si la restricción de cita única falla, se detecta ANTES de tocar ms-citas
        Atencion guardada = repo.saveAndFlush(a);
        if (req.citaId() != null) {
            citas.marcarAtendida(req.citaId(), user.token());
        }
        return AtencionResponse.desde(guardada);
    }

    /** Solo se corrige lo registrado (tipo, fecha, observaciones, peso). La cita y la mascota no se pueden cambiar. */
    @Transactional
    public AtencionResponse actualizar(Long id, AtencionRequest req) {
        validarTipoYPeso(req);
        Atencion a = buscar(id);
        aplicarCampos(a, req);
        return AtencionResponse.desde(repo.save(a));
    }

    @Transactional
    public void eliminar(Long id) {
        repo.delete(buscar(id));
    }

    // ------------------------------------------------------------------ reporte

    public ReporteAtencionesResponse reporte(LocalDate desde, LocalDate hasta) {
        LocalDate fin = hasta != null ? hasta : LocalDate.now();
        LocalDate ini = desde != null ? desde : fin.minusDays(30);
        if (ini.isAfter(fin)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "'desde' no puede ser posterior a 'hasta'");
        }

        List<Atencion> atenciones = repo.findByFechaBetween(ini, fin);

        Map<String, Long> porTipo = new LinkedHashMap<>();
        for (TipoAtencion t : TipoAtencion.values()) {
            porTipo.put(t.name(), atenciones.stream().filter(a -> a.getTipo() == t).count());
        }

        Map<String, Long> porVeterinario = new LinkedHashMap<>();
        for (Atencion a : atenciones) {
            porVeterinario.merge(a.getVeterinarioEmail(), 1L, Long::sum);
        }

        long conCita = atenciones.stream().filter(a -> a.getCitaId() != null).count();
        return new ReporteAtencionesResponse(ini, fin, atenciones.size(), conCita, atenciones.size() - conCita,
                porTipo, porVeterinario);
    }

    // ------------------------------------------------------------------ helpers

    private void validarCampos(AtencionRequest req) {
        if (req.citaId() == null && req.mascotaId() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Indica la cita (citaId) o, si llegó sin cita, la mascota (mascotaId)");
        }
        validarTipoYPeso(req);
    }

    private void validarTipoYPeso(AtencionRequest req) {
        if (req.tipo() == TipoAtencion.CONTROL_PESO && req.pesoKg() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El control de peso requiere indicar el peso en kg");
        }
    }

    private void aplicarCampos(Atencion a, AtencionRequest req) {
        a.setTipo(req.tipo());
        a.setFecha(req.fecha() != null ? req.fecha() : LocalDate.now());
        a.setObservaciones(req.observaciones() != null && !req.observaciones().isBlank() ? req.observaciones().trim() : null);
        a.setPesoKg(req.tipo() == TipoAtencion.CONTROL_PESO ? req.pesoKg() : null);
    }

    private Atencion buscar(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Atención no encontrada con id " + id));
    }

    private Atencion cargarConAcceso(Long id, UsuarioAutenticado user) {
        Atencion a = buscar(id);
        if (user.esDueno() && !a.getDuenoId().equals(user.id())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "No tienes acceso a esta atención");
        }
        return a;
    }
}
