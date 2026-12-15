package cl.sanmarcos.reportes.controller;

import cl.sanmarcos.reportes.model.ReporteGenerado;
import cl.sanmarcos.reportes.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reportes")
@Tag(name = "Reportes", description = "Consolidación de indicadores y reportes administrativos")
public class ReporteController {

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    @GetMapping("/resumen")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VETERINARIO', 'RECEPCIONISTA')")
    @Operation(summary = "Obtiene indicadores consolidados en tiempo real desde los 4 microservicios")
    public ResponseEntity<Object> obtenerResumen(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        return ResponseEntity.ok(reporteService.obtenerResumenTiempoReal(authHeader));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Lista todos los reportes históricos guardados")
    public ResponseEntity<List<ReporteGenerado>> listarReportes() {
        return ResponseEntity.ok(reporteService.listarTodos());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Obtiene el detalle de un reporte guardado por ID")
    public ResponseEntity<ReporteGenerado> obtenerPorId(@PathVariable Long id) {
        return reporteService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Genera y almacena un nuevo reporte consolidado")
    public ResponseEntity<ReporteGenerado> crearReporte(
            @RequestBody(required = false) Map<String, String> body,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        String titulo = body != null ? body.get("titulo") : null;
        String periodo = body != null ? body.get("periodo") : null;
        String observaciones = body != null ? body.get("observaciones") : null;
        ReporteGenerado creado = reporteService.generarYGuardar(titulo, periodo, observaciones, authHeader);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Actualiza el título u observaciones de un reporte existente")
    public ResponseEntity<ReporteGenerado> actualizarReporte(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        return reporteService.actualizarObservaciones(id, body.get("titulo"), body.get("observaciones"))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Elimina un reporte histórico")
    public ResponseEntity<Void> eliminarReporte(@PathVariable Long id) {
        return reporteService.eliminar(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}