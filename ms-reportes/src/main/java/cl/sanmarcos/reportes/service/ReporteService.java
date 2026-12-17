package cl.sanmarcos.reportes.service;

import cl.sanmarcos.reportes.client.FuentesClient;
import cl.sanmarcos.reportes.dto.*;
import cl.sanmarcos.reportes.exception.ApiException;
import cl.sanmarcos.reportes.model.ReporteSnapshot;
import cl.sanmarcos.reportes.repository.SnapshotRepository;
import cl.sanmarcos.reportes.security.UsuarioAutenticado;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

@Service
public class ReporteService {

    private final FuentesClient fuentes;
    private final SnapshotRepository snapshots;
    private final ObjectMapper mapper;

    public ReporteService(FuentesClient fuentes, SnapshotRepository snapshots, ObjectMapper mapper) {
        this.fuentes = fuentes;
        this.snapshots = snapshots;
        this.mapper = mapper;
    }

    public ConsolidadoResponse consolidado(LocalDate desde, LocalDate hasta, String token) {
        LocalDate fin = hasta != null ? hasta : LocalDate.now();
        LocalDate ini = desde != null ? desde : fin.minusDays(30);
        if (ini.isAfter(fin)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "'desde' no puede ser posterior a 'hasta'");
        }
        List<String> advertencias = new ArrayList<>();
        Map<String, Object> pac = intentar("pacientes", advertencias, () -> fuentes.pacientes(ini, fin, token));
        Map<String, Object> cit = intentar("citas", advertencias, () -> fuentes.citas(ini, fin, token));
        Map<String, Object> ate = intentar("atenciones", advertencias, () -> fuentes.atenciones(ini, fin, token));

        var resumen = new ConsolidadoResponse.Resumen(
                numero(pac, "totalPacientesNuevos"),
                numero(pac, "totalAtenciones"),
                numero(cit, "total"),
                decimal(cit, "tasaInasistenciaPorcentaje"),
                numero(ate, "totalAtenciones"));
        return new ConsolidadoResponse(ini, fin, LocalDateTime.now(), resumen, pac, cit, ate, advertencias);
    }

    private Map<String, Object> intentar(String nombre, List<String> advertencias, Supplier<Map<String, Object>> llamada) {
        try {
            return llamada.get();
        } catch (Exception e) {
            advertencias.add("El servicio de " + nombre + " no respondió; esa sección se omitió del reporte");
            return null;
        }
    }

    private static Long numero(Map<String, Object> m, String clave) {
        return m != null && m.get(clave) instanceof Number n ? n.longValue() : null;
    }

    private static Double decimal(Map<String, Object> m, String clave) {
        return m != null && m.get(clave) instanceof Number n ? n.doubleValue() : null;
    }

    // ------------------------------------------------------------------ snapshots

    public SnapshotResumen guardar(SnapshotRequest req, UsuarioAutenticado user) {
        ConsolidadoResponse c = consolidado(req.desde(), req.hasta(), user.token());
        try {
            String json = mapper.writeValueAsString(c);
            ReporteSnapshot s = snapshots.save(
                    new ReporteSnapshot(req.titulo().trim(), c.desde(), c.hasta(), json, user.email()));
            return SnapshotResumen.desde(s);
        } catch (JsonProcessingException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo serializar el reporte");
        }
    }

    public List<SnapshotResumen> listar() {
        return snapshots.findAllByOrderByCreadoEnDesc().stream().map(SnapshotResumen::desde).toList();
    }

    public SnapshotDetalle obtener(Long id) {
        ReporteSnapshot s = snapshots.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Reporte guardado no encontrado"));
        try {
            return new SnapshotDetalle(SnapshotResumen.desde(s),
                    mapper.readValue(s.getContenidoJson(), ConsolidadoResponse.class));
        } catch (JsonProcessingException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "El reporte guardado está dañado");
        }
    }

    public void eliminar(Long id) {
        if (!snapshots.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Reporte guardado no encontrado");
        }
        snapshots.deleteById(id);
    }
}
