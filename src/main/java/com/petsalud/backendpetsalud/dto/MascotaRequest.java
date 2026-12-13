package com.petsalud.backendpetsalud.dto;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record MascotaRequest(
        @NotBlank @Schema(example = "Pelusa") String nombre,
        @NotBlank @Schema(example = "Perro") String especie,
        @Schema(example = "Pastor Alemán") String raza,
        @Schema(example = "2024-05-10") LocalDate fechaNacimiento,
        @Schema(example = "Hembra") String sexo) {
}
