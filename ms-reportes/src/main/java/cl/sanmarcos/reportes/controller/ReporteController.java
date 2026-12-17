package cl.sanmarcos.reportes.controller;

import cl.sanmarcos.reportes.dto.*;
import cl.sanmarcos.reportes.security.UsuarioAutenticado;
import cl.sanmarcos.reportes.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reportes")
@Tag(name = "Reportes")
public class ReporteController {

    private final ReporteService service;

    public ReporteController(ReporteService service) {
        this.service = service;
    }

    @GetMapping("/consolidado")
    @Operation(summary = "Reporte único por período: combina pacientes, citas y atenciones (por defecto, últimos 30 días)")
    public ConsolidadoResponse consolidado(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @AuthenticationPrincipal UsuarioAutenticado user) {
        return service.consolidado(desde, hasta, user.token());
    }

    @PostMapping("/snapshots")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Genera el consolidado del período y lo guarda congelado con un título")
    public SnapshotResumen guardar(@Valid @RequestBody SnapshotRequest req, @AuthenticationPrincipal UsuarioAutenticado user) {
        return service.guardar(req, user);
    }

    @GetMapping("/snapshots")
    @Operation(summary = "Lista los reportes guardados (más recientes primero)")
    public List<SnapshotResumen> listar() {
        return service.listar();
    }

    @GetMapping("/snapshots/{id}")
    @Operation(summary = "Obtiene un reporte guardado con todo su contenido")
    public SnapshotDetalle obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @DeleteMapping("/snapshots/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina un reporte guardado (solo Administrador)")
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
