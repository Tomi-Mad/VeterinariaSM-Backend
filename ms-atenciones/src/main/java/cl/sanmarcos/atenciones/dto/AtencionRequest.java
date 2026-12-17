package cl.sanmarcos.atenciones.dto;

import cl.sanmarcos.atenciones.model.TipoAtencion;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Registro de una atención. Se indica la cita (citaId) si el paciente venía con hora agendada;
 * si llegó sin cita, se indica la mascota (mascotaId). Al editar solo cambian tipo, fecha, observaciones y peso.
 */
public record AtencionRequest(
        Long citaId,
        Long mascotaId,
        @NotNull(message = "El tipo de atención es obligatorio") TipoAtencion tipo,
        @PastOrPresent(message = "La fecha de la atención no puede ser futura") LocalDate fecha,
        @Size(max = 1000, message = "Las observaciones no pueden superar los 1000 caracteres") String observaciones,
        @DecimalMin(value = "0.1", message = "El peso debe ser mayor a 0") @DecimalMax(value = "200", message = "El peso no puede superar 200 kg") BigDecimal pesoKg
) {}
