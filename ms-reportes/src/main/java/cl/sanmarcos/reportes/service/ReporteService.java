package cl.sanmarcos.reportes.service;

import cl.sanmarcos.reportes.model.ReporteGenerado;
import cl.sanmarcos.reportes.repository.ReporteRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class ReporteService {

    private final ReporteRepository reporteRepository;
    private final RestTemplate restTemplate;

    @Value("${app.usuarios.url}")
    private String usuariosUrl;

    @Value("${app.pacientes.url}")
    private String pacientesUrl;

    @Value("${app.citas.url}")
    private String citasUrl;

    @Value("${app.atenciones.url}")
    private String atencionesUrl;

    public ReporteService(ReporteRepository reporteRepository, RestTemplate restTemplate) {
        this.reporteRepository = reporteRepository;
        this.restTemplate = restTemplate;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private List consultarLista(String url, String authHeader) {
        try {
            HttpHeaders headers = new HttpHeaders();
            if (authHeader != null && !authHeader.isBlank()) {
                headers.set("Authorization", authHeader);
            }
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            ResponseEntity<List> response = restTemplate.exchange(url, HttpMethod.GET, entity, List.class);
            return response.getBody() != null ? response.getBody() : Collections.emptyList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    @SuppressWarnings("rawtypes")
    public Map<String, Object> obtenerResumenTiempoReal(String authHeader) {
        List usuarios = consultarLista(usuariosUrl, authHeader);
        List mascotas = consultarLista(pacientesUrl, authHeader);
        List citas = consultarLista(citasUrl, authHeader);
        List atenciones = consultarLista(atencionesUrl, authHeader);

        long pendientes = citas.stream().filter(c -> "PENDIENTE".equalsIgnoreCase(String.valueOf(((Map) c).get("estado")))).count();
        long confirmadas = citas.stream().filter(c -> "CONFIRMADA".equalsIgnoreCase(String.valueOf(((Map) c).get("estado")))).count();
        long atendidas = citas.stream().filter(c -> "ATENDIDA".equalsIgnoreCase(String.valueOf(((Map) c).get("estado")))).count();
        long canceladas = citas.stream().filter(c -> "CANCELADA".equalsIgnoreCase(String.valueOf(((Map) c).get("estado")))).count();

        Map<String, Object> resumen = new LinkedHashMap<>();
        resumen.put("fechaConsulta", LocalDateTime.now());
        resumen.put("totalUsuarios", usuarios.size());
        resumen.put("totalMascotas", mascotas.size());
        resumen.put("totalCitas", citas.size());
        resumen.put("citasPorEstado", Map.of(
                "PENDIENTE", pendientes,
                "CONFIRMADA", confirmadas,
                "ATENDIDA", atendidas,
                "CANCELADA", canceladas
        ));
        resumen.put("totalAtenciones", atenciones.size());
        return resumen;
    }

    @SuppressWarnings("unchecked")
    public ReporteGenerado generarYGuardar(String titulo, String periodo, String observaciones, String authHeader) {
        Map<String, Object> resumen = obtenerResumenTiempoReal(authHeader);
        Map<String, Long> estados = (Map<String, Long>) resumen.get("citasPorEstado");

        ReporteGenerado reporte = new ReporteGenerado();
        reporte.setTitulo(titulo != null && !titulo.isBlank() ? titulo : "Reporte General Clínica");
        reporte.setPeriodo(periodo != null && !periodo.isBlank() ? periodo : "Actual");
        reporte.setTotalUsuarios((Integer) resumen.get("totalUsuarios"));
        reporte.setTotalMascotas((Integer) resumen.get("totalMascotas"));
        reporte.setTotalCitas((Integer) resumen.get("totalCitas"));
        reporte.setCitasPendientes(estados.get("PENDIENTE").intValue());
        reporte.setCitasConfirmadas(estados.get("CONFIRMADA").intValue());
        reporte.setCitasAtendidas(estados.get("ATENDIDA").intValue());
        reporte.setCitasCanceladas(estados.get("CANCELADA").intValue());
        reporte.setTotalAtenciones((Integer) resumen.get("totalAtenciones"));
        reporte.setObservaciones(observaciones);
        reporte.setFechaGeneracion(LocalDateTime.now());

        return reporteRepository.save(reporte);
    }

    public List<ReporteGenerado> listarTodos() {
        return reporteRepository.findAll();
    }

    public Optional<ReporteGenerado> buscarPorId(Long id) {
        return reporteRepository.findById(id);
    }

    public Optional<ReporteGenerado> actualizarObservaciones(Long id, String titulo, String observaciones) {
        return reporteRepository.findById(id).map(r -> {
            if (titulo != null) r.setTitulo(titulo);
            if (observaciones != null) r.setObservaciones(observaciones);
            return reporteRepository.save(r);
        });
    }

    public boolean eliminar(Long id) {
        if (!reporteRepository.existsById(id)) return false;
        reporteRepository.deleteById(id);
        return true;
    }
}