package cl.sanmarcos.notificaciones.controller;

import cl.sanmarcos.notificaciones.dto.GeneracionResponse;
import cl.sanmarcos.notificaciones.dto.NotificacionResponse;
import cl.sanmarcos.notificaciones.security.UsuarioAutenticado;
import cl.sanmarcos.notificaciones.service.NotificacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notificaciones")
@Tag(name = "Notificaciones")
public class NotificacionController {

    private final NotificacionService service;

    public NotificacionController(NotificacionService service) {
        this.service = service;
    }

    @PostMapping("/generar")
    @Operation(summary = "Genera recordatorios de citas de mañana y avisos de vacunas por vencer (Administrador/Recepcionista)")
    public GeneracionResponse generar(@AuthenticationPrincipal UsuarioAutenticado user) {
        return service.generar(user.token());
    }

    @GetMapping
    @Operation(summary = "Lista avisos: el dueño ve los suyos; el personal ve todos (filtro opcional ?duenoId)")
    public List<NotificacionResponse> listar(@AuthenticationPrincipal UsuarioAutenticado user,
                                             @RequestParam(required = false) Long duenoId) {
        return service.listar(user, duenoId);
    }

    @GetMapping("/no-leidas/cantidad")
    @Operation(summary = "Cantidad de avisos no leídos del usuario (para la campana del menú)")
    public Map<String, Long> cantidadNoLeidas(@AuthenticationPrincipal UsuarioAutenticado user) {
        return Map.of("cantidad", service.cantidadNoLeidas(user));
    }

    @PatchMapping("/{id}/leida")
    @Operation(summary = "Marca un aviso como leído")
    public NotificacionResponse marcarLeida(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado user) {
        return service.marcarLeida(id, user);
    }

    @PatchMapping("/leer-todas")
    @Operation(summary = "Marca como leídos todos los avisos del usuario")
    public Map<String, Integer> leerTodas(@AuthenticationPrincipal UsuarioAutenticado user) {
        return Map.of("marcadas", service.marcarTodasLeidas(user));
    }
}
