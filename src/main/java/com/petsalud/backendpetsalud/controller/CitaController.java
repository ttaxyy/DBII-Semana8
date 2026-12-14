package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.CitaRequest;
import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.service.CitaService;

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
import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.Valid;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping(value="/api/citas", produces = MediaTypes.HAL_JSON_VALUE)
@Tag(name = "Cita", description = "Operaciones relacionadas con el agendamiento y seguimiento de citas.")
public class CitaController {

    @Autowired
    private CitaService citaService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary="Agrega una cita nueva.")
    @ApiResponse(responseCode = "201", description = "Cita agregada.", content= @Content(schema= @Schema(implementation= Cita.class)))
    @ApiResponse(responseCode = "400", description = "Datos inválidos.")
    public ResponseEntity<EntityModel<Cita>> agendarCita(@Valid @RequestBody CitaRequest datos) {
        Cita nuevaCita = citaService.agendarCita(datos);
        EntityModel<Cita> recurso = conEnlaces(nuevaCita);
        return ResponseEntity.created(recurso.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(recurso);
    }

    @GetMapping
    @Operation(summary="Lista todas las citas.", description="Devuelve una lista de todas las citas.")
    @ApiResponse(responseCode = "200", description = "Listado obtenido.", content= @Content(array= @ArraySchema(schema= @Schema(implementation= Cita.class))))
    public CollectionModel<EntityModel<Cita>> listarTodasLasCitas() {
        List<EntityModel<Cita>> citas = citaService.listarTodasLasCitas().stream().map(this::conEnlaces).toList();
        return CollectionModel.of(citas,
                linkTo(methodOn(CitaController.class).listarTodasLasCitas()).withSelfRel(),
                linkTo(methodOn(CitaController.class).agendarCita(null)).withRel("crear-cita"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene una cita específica.")
    @ApiResponse(responseCode = "200", description = "Cita obtenida.", content= @Content(schema= @Schema(implementation= Cita.class)))
    @ApiResponse(responseCode = "404", description = "Cita no encontrada.")
    public ResponseEntity<EntityModel<Cita>> obtenerCitaPorId(@PathVariable Long id) {
        return citaService.obtenerCitaPorId(id)
                .map(this::conEnlaces)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/estado")
    @Operation(summary = "Actualiza el estado de una cita.")
    @ApiResponse(responseCode = "200", description = "Estado actualizado.", content= @Content(schema= @Schema(implementation= Cita.class)))
    @ApiResponse(responseCode = "404", description = "Cita no encontrada.")
    public ResponseEntity<EntityModel<Cita>> actualizarEstadoCita(
            @PathVariable Long id, @RequestParam String estado) {
        Cita citaActualizada = citaService.actualizarEstadoCita(id, estado);
        return ResponseEntity.ok(conEnlaces(citaActualizada));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancela una cita específica.")
    @ApiResponse(responseCode = "204", description = "Cita cancelada.")
    public ResponseEntity<Void> cancelarCita(@PathVariable Long id) {
        citaService.cancelarCita(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/mascota/{mascotaId}")
    @Operation(summary = "Lista las citas para una mascota específica.")
    @ApiResponse(responseCode = "200", description = "Citas obtenidas.", content= @Content(array= @ArraySchema(schema= @Schema(implementation= Cita.class))))
    @ApiResponse(responseCode = "404", description = "Mascota no encontrada.")
    public CollectionModel<EntityModel<Cita>> listarCitasPorMascota(@PathVariable Long mascotaId) {
        List<Cita> citas = citaService.listarCitasPorMascota(mascotaId);
        return CollectionModel.of(
                citas.stream().map(this::conEnlaces).toList(),
                linkTo(methodOn(CitaController.class).listarCitasPorMascota(mascotaId)).withSelfRel(),
                linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(mascotaId)).withRel("mascota"));
    }

    @GetMapping("/veterinario/{veterinarioId}")
    @Operation(summary = "Lista las citas para un veterinario específico.")
    @ApiResponse(responseCode = "200", description = "Citas obtenidas.", content= @Content(array= @ArraySchema(schema= @Schema(implementation= Cita.class))))
    @ApiResponse(responseCode = "404", description = "Veterinario no encontrado.")
    public CollectionModel<EntityModel<Cita>> listarCitasPorVeterinario(@PathVariable Long veterinarioId) {
        List<Cita> citas = citaService.listarCitasPorVeterinario(veterinarioId);
        return CollectionModel.of(
                citas.stream().map(this::conEnlaces).toList(),
                linkTo(methodOn(CitaController.class).listarCitasPorVeterinario(veterinarioId)).withSelfRel(),
                linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(veterinarioId)).withRel("veterinario"));
    }

    @GetMapping("/entre-fechas")
    @Operation(summary = "Lista las citas entre dos fechas específicas.")
    @ApiResponse(responseCode = "200", description = "Citas obtenidas.", content= @Content(array= @ArraySchema(schema= @Schema(implementation= Cita.class))))
    public CollectionModel<EntityModel<Cita>> listarCitasEntreFechas(
            @RequestParam String inicio,
            @RequestParam String fin) {
        LocalDateTime inicioParsed = LocalDateTime.parse(inicio);
        LocalDateTime finParsed = LocalDateTime.parse(fin);
        List<Cita> citas = citaService.listarCitasEntreFechas(inicioParsed, finParsed);
        return CollectionModel.of(
                citas.stream().map(this::conEnlaces).toList(),
                linkTo(methodOn(CitaController.class).listarCitasEntreFechas(inicio, fin)).withSelfRel());
    }

    private EntityModel<Cita> conEnlaces(Cita cita) {
        EntityModel<Cita> recurso =  EntityModel.of(cita,
                linkTo(methodOn(CitaController.class).obtenerCitaPorId(cita.getId())).withSelfRel(),
                linkTo(methodOn(CitaController.class).listarTodasLasCitas()).withRel("citas"),
                linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(cita.getMascota().getId())).withRel("mascota"),
                linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(cita.getVeterinario().getId())).withRel("veterinario"),
                linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(cita.getMascota().getId())).withRel("expedientes"));

        return recurso;
    }
}
