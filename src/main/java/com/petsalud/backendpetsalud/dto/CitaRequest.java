package com.petsalud.backendpetsalud.dto;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CitaRequest(
        @NotNull @Positive @Schema(example = "1") Long mascotaId,
        @NotNull @Positive @Schema(example = "2") Long veterinarioId,
        @NotNull @Schema(example = "2026-12-14T10:30:00") LocalDateTime fechaHora,
        @NotBlank @Schema(example = "Control") String motivo) {
}
