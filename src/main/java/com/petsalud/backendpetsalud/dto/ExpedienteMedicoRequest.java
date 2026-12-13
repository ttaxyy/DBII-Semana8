package com.petsalud.backendpetsalud.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record ExpedienteMedicoRequest(
        @NotBlank @Schema(example = "Control anual") String descripcion,
        @NotBlank @Schema(example = "Paciente en buen estado") String diagnostico,
        @NotBlank @Schema(example = "Continuar controles preventivos") String tratamiento) {
}
