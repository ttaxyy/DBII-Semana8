package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Recompensa;
import com.petsalud.backendpetsalud.service.RecompensaService;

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
@RequestMapping(value="/api/recompensas", produces = MediaTypes.HAL_JSON_VALUE)
@Tag(name = "Recompensa", description = "Gestión de puntos acumulados y canjeados.")
public class RecompensaController {

    @Autowired
    private RecompensaService recompensaService;

    @PostMapping("/usuario/{usuarioId}")
    @Operation(summary = "Agrega una nueva recompensa.")
    @ApiResponse(responseCode = "200", description = "Recompensa agregada.", content= @Content(schema= @Schema(implementation= Recompensa.class)))
    @ApiResponse(responseCode = "400", description = "Datos inválidos.")
    public ResponseEntity<Recompensa> agregarRecompensa(@PathVariable Long usuarioId, @RequestBody Recompensa recompensa) {
        Recompensa nuevaRecompensa = recompensaService.agregarRecompensa(usuarioId, recompensa);
        return ResponseEntity.ok(nuevaRecompensa);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene una recompensa específica.")
    @ApiResponse(responseCode = "200", description = "Recompensa obtenida.", content= @Content(schema= @Schema(implementation= Recompensa.class)))
    @ApiResponse(responseCode = "404", description = "Recompensa no encontrada.")
    public ResponseEntity<Recompensa> obtenerRecompensaPorId(@PathVariable Long id) {
        return recompensaService.obtenerRecompensaPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(summary = "Lista las recompensas de un usuario específico.")
    @ApiResponse(responseCode = "200", description = "Listado obtenido.", content= @Content(array= @ArraySchema(schema= @Schema(implementation= Recompensa.class))))
    public ResponseEntity<List<Recompensa>> listarRecompensasPorUsuario(@PathVariable Long usuarioId) {
        List<Recompensa> recompensas = recompensaService.listarRecompensasPorUsuario(usuarioId);
        return ResponseEntity.ok(recompensas);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina una recompensa específica.")
    @ApiResponse(responseCode = "204", description = "Recompensa eliminada.")
    public ResponseEntity<Void> eliminarRecompensa(@PathVariable Long id) {
        recompensaService.eliminarRecompensa(id);
        return ResponseEntity.noContent().build();
    }
}
