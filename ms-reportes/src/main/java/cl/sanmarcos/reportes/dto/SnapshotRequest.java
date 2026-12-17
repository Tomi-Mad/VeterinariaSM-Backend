package cl.sanmarcos.reportes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record SnapshotRequest(
        @NotBlank(message = "El título es obligatorio") @Size(max = 120) String titulo,
        LocalDate desde,
        LocalDate hasta
) {}
