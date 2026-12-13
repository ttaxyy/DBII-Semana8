package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.service.ExpedienteMedicoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping(value="/api/expedientes", produces = MediaTypes.HAL_JSON_VALUE)
@Tag(name = "Expediente Médico", description = "Gestión de diagnósticos, tratamientos y observaciones.")
public class ExpedienteMedicoController {

    @Autowired
    private ExpedienteMedicoService expedienteMedicoService;

    @PostMapping
    @Operation(summary="Agrega un nuevo registro.")
    public ResponseEntity<ExpedienteMedico> agregarRegistro(
            @RequestParam Long mascotaId,
            @RequestParam Long veterinarioId,
            @RequestBody ExpedienteMedico registro) {
        ExpedienteMedico nuevoRegistro = expedienteMedicoService.agregarRegistro(mascotaId, veterinarioId, registro);
        return ResponseEntity.ok(nuevoRegistro);
    }

    @GetMapping
    @Operation(summary="Lista todos los expedientes médicos.")
    @ApiResponse(responseCode = "200", description = "Listado obtenido.", content= @Content(array= @ArraySchema(schema= @Schema(implementation= ExpedienteMedico.class))))
    @ApiResponse(responseCode = "404", description = "No se encontraron expedientes.")
    public ResponseEntity<List<ExpedienteMedico>> listarTodasLosExpedientes() {
        List<ExpedienteMedico> expedientes = expedienteMedicoService.listarTodasLosExpedientes();
        return ResponseEntity.ok(expedientes);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene un expediente médico específico.")
    @ApiResponse(responseCode = "200", description = "Expediente obtenido.", content= @Content(schema= @Schema(implementation= ExpedienteMedico.class)))
    @ApiResponse(responseCode = "404", description = "Expediente no encontrado.")
    public ResponseEntity<ExpedienteMedico> obtenerRegistroPorId(@PathVariable Long id) {
        return expedienteMedicoService.obtenerRegistroPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/mascota/{mascotaId}")
    @Operation(summary = "Lista los registros de una mascota específica.")
    @ApiResponse(responseCode = "200", description = "Registros obtenidos.", content= @Content(array= @ArraySchema(schema= @Schema(implementation= ExpedienteMedico.class))))
    @ApiResponse(responseCode = "404", description = "No se encontraron registros.")
    public ResponseEntity<List<ExpedienteMedico>> listarRegistrosPorMascota(@PathVariable Long mascotaId) {
        List<ExpedienteMedico> registros = expedienteMedicoService.listarRegistrosPorMascota(mascotaId);
        return ResponseEntity.ok(registros);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina un registro específico.")
    @ApiResponse(responseCode = "204", description = "Registro eliminado.")
    public ResponseEntity<Void> eliminarRegistro(@PathVariable Long id) {
        expedienteMedicoService.eliminarRegistro(id);
        return ResponseEntity.noContent().build();
    }
}
