package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.ExpedienteMedicoRequest;
import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.service.ExpedienteMedicoService;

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
@RequestMapping(value="/api/expedientes", produces = MediaTypes.HAL_JSON_VALUE)
@Tag(name = "Expediente Médico", description = "Gestión de diagnósticos, tratamientos y observaciones.")
public class ExpedienteMedicoController {

    @Autowired
    private ExpedienteMedicoService expedienteMedicoService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary="Agrega un nuevo registro.")
    @ApiResponse(responseCode = "201", description = "Registro agregado.", content= @Content(schema= @Schema(implementation= ExpedienteMedico.class)))
    public ResponseEntity<EntityModel<ExpedienteMedico>> agregarRegistro(
            @RequestParam Long mascotaId,
            @RequestParam Long veterinarioId,
            @Valid @RequestBody ExpedienteMedicoRequest datos) {
        ExpedienteMedico nuevoRegistro = expedienteMedicoService.agregarRegistro(mascotaId, veterinarioId, datos);
        EntityModel<ExpedienteMedico> recurso = conEnlaces(nuevoRegistro);
        return ResponseEntity.created(recurso.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(recurso);
    }

    @GetMapping
    @Operation(summary="Lista todos los expedientes médicos.")
    @ApiResponse(responseCode = "200", description = "Listado obtenido.", content= @Content(array= @ArraySchema(schema= @Schema(implementation= ExpedienteMedico.class))))
    @ApiResponse(responseCode = "404", description = "No se encontraron expedientes.")
    public CollectionModel<EntityModel<ExpedienteMedico>> listarTodasLosExpedientes() {
        List<ExpedienteMedico> expedientes = expedienteMedicoService.listarTodasLosExpedientes();
        return CollectionModel.of(
                expedientes.stream().map(this::conEnlaces).toList(),
                linkTo(methodOn(ExpedienteMedicoController.class).listarTodasLosExpedientes()).withSelfRel(),
                linkTo(methodOn(ExpedienteMedicoController.class).agregarRegistro(null, null, null)).withRel("crear-expediente"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene un expediente médico específico.")
    @ApiResponse(responseCode = "200", description = "Expediente obtenido.", content= @Content(schema= @Schema(implementation= ExpedienteMedico.class)))
    @ApiResponse(responseCode = "404", description = "Expediente no encontrado.")
    public ResponseEntity<EntityModel<ExpedienteMedico>> obtenerRegistroPorId(@PathVariable Long id) {
        return expedienteMedicoService.obtenerRegistroPorId(id)
                .map(this::conEnlaces)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/mascota/{mascotaId}")
    @Operation(summary = "Lista los registros de una mascota específica.")
    @ApiResponse(responseCode = "200", description = "Registros obtenidos.", content= @Content(array= @ArraySchema(schema= @Schema(implementation= ExpedienteMedico.class))))
    @ApiResponse(responseCode = "404", description = "No se encontraron registros.")
    public CollectionModel<EntityModel<ExpedienteMedico>> listarRegistrosPorMascota(
            @PathVariable Long mascotaId) {
        List<ExpedienteMedico> registros = expedienteMedicoService.listarRegistrosPorMascota(mascotaId);
        return CollectionModel.of(
                registros.stream().map(this::conEnlaces).toList(),
                linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(mascotaId)).withSelfRel(),
                linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(mascotaId)).withRel("mascota"),
                linkTo(methodOn(ExpedienteMedicoController.class).agregarRegistro(mascotaId, null, null)).withRel("crear-expediente"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina un registro específico.")
    @ApiResponse(responseCode = "204", description = "Registro eliminado.")
    public ResponseEntity<Void> eliminarRegistro(@PathVariable Long id) {
        expedienteMedicoService.eliminarRegistro(id);
        return ResponseEntity.noContent().build();
    }

    private EntityModel<ExpedienteMedico> conEnlaces(ExpedienteMedico expediente) {
        EntityModel<ExpedienteMedico> recurso= EntityModel.of(
                expediente,
                linkTo(methodOn(ExpedienteMedicoController.class).obtenerRegistroPorId(expediente.getId())).withSelfRel(),
                linkTo(methodOn(ExpedienteMedicoController.class).listarTodasLosExpedientes()).withRel("expedientes"),
                linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(expediente.getMascota().getId())).withRel("mascota"),
                linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(expediente.getVeterinario().getId())).withRel("veterinario"));
        return recurso;
    }
}
