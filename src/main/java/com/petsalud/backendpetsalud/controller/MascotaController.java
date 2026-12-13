package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.service.MascotaService;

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
@RequestMapping(value="/api/mascotas", produces = MediaTypes.HAL_JSON_VALUE)
@Tag(name = "Mascota", description = "Gestión de información de las mascotas.")
public class MascotaController {

    @Autowired
    private MascotaService mascotaService;

    @PostMapping("/propietario/{propietarioId}")
    @Operation(summary = "Registra una nueva mascota.")
    public ResponseEntity<Mascota> registrarMascota(@PathVariable Long propietarioId, @RequestBody Mascota mascota) {
        Mascota nuevaMascota = mascotaService.registrarMascota(mascota, propietarioId);
        return ResponseEntity.ok(nuevaMascota);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene una mascota específica.")
    @ApiResponse(responseCode = "200", description = "Mascota obtenida.", content= @Content(schema= @Schema(implementation= Mascota.class)))
    @ApiResponse(responseCode = "404", description = "Mascota no encontrada.")
    public ResponseEntity<Mascota> obtenerMascotaPorId(@PathVariable Long id) {
        return mascotaService.obtenerMascotaPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza una mascota específica.")
    @ApiResponse(responseCode = "200", description = "Mascota actualizada.", content= @Content(schema= @Schema(implementation= Mascota.class)))
    @ApiResponse(responseCode = "404", description = "Mascota no encontrada.")
    public ResponseEntity<Mascota> actualizarMascota(@PathVariable Long id, @RequestBody Mascota mascota) {
        Mascota mascotaActualizada = mascotaService.actualizarMascota(id, mascota);
        return ResponseEntity.ok(mascotaActualizada);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina una mascota específica.")
    @ApiResponse(responseCode = "204", description = "Mascota eliminada.")
    public ResponseEntity<Void> eliminarMascota(@PathVariable Long id) {
        mascotaService.eliminarMascota(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/propietario/{propietarioId}")
    @Operation(summary = "Lista las mascotas de un propietario específico.")
    @ApiResponse(responseCode = "200", description = "Mascotas obtenidas.", content= @Content(array= @ArraySchema(schema= @Schema(implementation= Mascota.class))))
    public ResponseEntity<List<Mascota>> listarMascotasPorPropietario(@PathVariable Long propietarioId) {
        List<Mascota> mascotas = mascotaService.listarMascotasPorPropietario(propietarioId);
        return ResponseEntity.ok(mascotas);
    }
}
