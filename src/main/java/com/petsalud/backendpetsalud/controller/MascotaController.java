package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.MascotaRequest;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.service.MascotaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import jakarta.validation.Valid;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping(value="/api/mascotas", produces = MediaTypes.HAL_JSON_VALUE)
@Tag(name = "Mascota", description = "Gestión de información de las mascotas.")
public class MascotaController {

    @Autowired
    private MascotaService mascotaService;

    @PostMapping(value = "/propietario/{propietarioId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Registra una nueva mascota.")
    @ApiResponse(responseCode = "201", description = "Mascota registrada.", content= @Content(schema= @Schema(implementation= Mascota.class)))
    public ResponseEntity<EntityModel<Mascota>> registrarMascota(
            @PathVariable Long propietarioId, @Valid @RequestBody MascotaRequest datos) {
        Mascota nuevaMascota = mascotaService.registrarMascota(datos, propietarioId);
        EntityModel<Mascota> recurso = conEnlaces(nuevaMascota);
        return ResponseEntity.created(recurso.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(recurso);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene una mascota específica.")
    @ApiResponse(responseCode = "200", description = "Mascota obtenida.", content= @Content(schema= @Schema(implementation= Mascota.class)))
    @ApiResponse(responseCode = "404", description = "Mascota no encontrada.")
    public ResponseEntity<EntityModel<Mascota>> obtenerMascotaPorId(@PathVariable Long id) {
        return mascotaService.obtenerMascotaPorId(id)
                .map(this::conEnlaces)        
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza una mascota específica.")
    @ApiResponse(responseCode = "200", description = "Mascota actualizada.", content= @Content(schema= @Schema(implementation= Mascota.class)))
    @ApiResponse(responseCode = "404", description = "Mascota no encontrada.")
    public ResponseEntity<EntityModel<Mascota>> actualizarMascota(
            @PathVariable Long id, @Valid @RequestBody MascotaRequest datos) {
        Mascota mascotaActualizada = mascotaService.actualizarMascota(id, datos);
        return ResponseEntity.ok(conEnlaces(mascotaActualizada));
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
    public CollectionModel<EntityModel<Mascota>> listarMascotasPorPropietario(
            @PathVariable Long propietarioId) {
        List<Mascota> mascotas = mascotaService.listarMascotasPorPropietario(propietarioId);
        return CollectionModel.of(
                mascotas.stream().map(this::conEnlaces).toList(),
                linkTo(methodOn(MascotaController.class).listarMascotasPorPropietario(propietarioId)).withSelfRel(),
                linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(propietarioId)).withRel("propietario"),
                linkTo(methodOn(MascotaController.class).registrarMascota(propietarioId, null)).withRel("crear-mascota"));
    }

    private EntityModel<Mascota> conEnlaces(Mascota mascota) {
        EntityModel<Mascota> recurso = EntityModel.of(
                mascota,
                linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(mascota.getId())).withSelfRel(),
                linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(mascota.getPropietario().getId())).withRel("propietario"),
                linkTo(methodOn(CitaController.class).listarCitasPorMascota(mascota.getId())).withRel("citas"),
                linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(mascota.getId())).withRel("expedientes"));

        return recurso;
    }
}
