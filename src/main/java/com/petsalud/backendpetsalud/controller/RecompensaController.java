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
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping(value="/api/recompensas", produces = MediaTypes.HAL_JSON_VALUE)
@Tag(name = "Recompensa", description = "Gestión de puntos acumulados y canjeados.")
public class RecompensaController {

    @Autowired
    private RecompensaService recompensaService;

    @PostMapping(value="/usuario/{usuarioId}", consumes= MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Agrega una nueva recompensa.")
    @ApiResponse(responseCode = "200", description = "Recompensa agregada.", content= @Content(schema= @Schema(implementation= Recompensa.class)))
    @ApiResponse(responseCode = "400", description = "Datos inválidos.")
    public ResponseEntity<EntityModel<Recompensa>> agregarRecompensa(@PathVariable Long usuarioId, @RequestBody Recompensa recompensa) {
        Recompensa nuevaRecompensa = recompensaService.agregarRecompensa(usuarioId, recompensa);
        EntityModel<Recompensa> recurso = conEnlaces(nuevaRecompensa);
        return ResponseEntity.created(recurso.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(recurso);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene una recompensa específica.")
    @ApiResponse(responseCode = "200", description = "Recompensa obtenida.", content= @Content(schema= @Schema(implementation= Recompensa.class)))
    @ApiResponse(responseCode = "404", description = "Recompensa no encontrada.")
    public ResponseEntity<EntityModel<Recompensa>> obtenerRecompensaPorId(@PathVariable Long id) {
        return recompensaService.obtenerRecompensaPorId(id)
                .map(this::conEnlaces)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(summary = "Lista las recompensas de un usuario específico.")
    @ApiResponse(responseCode = "200", description = "Listado obtenido.", content= @Content(array= @ArraySchema(schema= @Schema(implementation= Recompensa.class))))
    @ApiResponse(responseCode = "404", description = "No se encontraron recompensas.")
    public CollectionModel<EntityModel<Recompensa>> listarRecompensasPorUsuario(@PathVariable Long usuarioId) {
        List<EntityModel<Recompensa>> recompensas = recompensaService.listarRecompensasPorUsuario(usuarioId).stream().map(this::conEnlaces).toList();
        return CollectionModel.of(recompensas,
                linkTo(methodOn(RecompensaController.class).listarRecompensasPorUsuario(usuarioId)).withSelfRel(),
                linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(usuarioId)).withRel("usuario"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina una recompensa específica.")
    @ApiResponse(responseCode = "204", description = "Recompensa eliminada.")
    public ResponseEntity<Void> eliminarRecompensa(@PathVariable Long id) {
        recompensaService.eliminarRecompensa(id);
        return ResponseEntity.noContent().build();
    }

    private EntityModel<Recompensa> conEnlaces(Recompensa recompensa) {
        EntityModel<Recompensa> recurso =  EntityModel.of(recompensa,
                linkTo(methodOn(RecompensaController.class).obtenerRecompensaPorId(recompensa.getId())).withSelfRel(),
                linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(recompensa.getUsuario().getId())).withRel("usuario")
            );
        return recurso;
    }
}
