package cl.sanmarcos.notificaciones.dto;

import java.util.List;

/** Resultado de una corrida de generación de avisos. */
public record GeneracionResponse(
        int recordatoriosCitaNuevos, int vacunasPorVencerNuevas, int omitidosPorDuplicado, List<String> advertencias
) {}
