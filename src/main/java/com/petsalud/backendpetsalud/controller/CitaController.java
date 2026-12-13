package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.service.CitaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/citas")
@Tag(name = "Cita", description = "Operaciones relacionadas con el agendamiento y seguimiento de citas.")
public class CitaController {

    @Autowired
    private CitaService citaService;

    @PostMapping
    @Operation(summary="Agrega una cita nueva.")
    @ApiResponse(responseCode = "200", description = "Cita agregada.", content= @Content(array= @ArraySchema(schema= @Schema(implementation= Cita.class))))
    @ApiResponse(responseCode = "400", description = "Datos inválidos.")
    public ResponseEntity<Cita> agendarCita(
            @RequestParam Long mascotaId,
            @RequestParam Long veterinarioId,
            @RequestParam String fechaHora, // Formato ISO 8601
            @RequestParam String motivo) {
        LocalDateTime fechaHoraParsed = LocalDateTime.parse(fechaHora);
        Cita nuevaCita = citaService.agendarCita(mascotaId, veterinarioId, fechaHoraParsed, motivo);
        return ResponseEntity.ok(nuevaCita);
    }

    @GetMapping
    @Operation(summary="Lista todas las citas.", description="Devuelve una lista de todas las citas.")
    @ApiResponse(responseCode = "200", description = "Listado obtenido.", content= @Content(array= @ArraySchema(schema= @Schema(implementation= Cita.class))))
    @ApiResponse(responseCode = "404", description = "No se encontraron citas.")
    public ResponseEntity<List<Cita>> listarTodasLasCitas() {
        List<Cita> citas = citaService.listarTodasLasCitas();
        return ResponseEntity.ok(citas);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene una cita específica.")
    @ApiResponse(responseCode = "200", description = "Cita obtenida.", content= @Content(schema= @Schema(implementation= Cita.class)))
    @ApiResponse(responseCode = "404", description = "Cita no encontrada.")
    public ResponseEntity<Cita> obtenerCitaPorId(@PathVariable Long id) {
        return citaService.obtenerCitaPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/estado")
    @Operation(summary = "Actualiza el estado de una cita.")
    @ApiResponse(responseCode = "200", description = "Estado actualizado.", content= @Content(schema= @Schema(implementation= Cita.class)))
    @ApiResponse(responseCode = "404", description = "Cita no encontrada.")
    public ResponseEntity<Cita> actualizarEstadoCita(@PathVariable Long id, @RequestParam String estado) {
        Cita citaActualizada = citaService.actualizarEstadoCita(id, estado);
        return ResponseEntity.ok(citaActualizada);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancela una cita específica.")
    public ResponseEntity<Void> cancelarCita(@PathVariable Long id) {
        citaService.cancelarCita(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/mascota/{mascotaId}")
    @Operation(summary = "Lista las citas para una mascota específica.")
    @ApiResponse(responseCode = "200", description = "Citas obtenidas.", content= @Content(array= @ArraySchema(schema= @Schema(implementation= Cita.class))))
    @ApiResponse(responseCode = "404", description = "Mascota no encontrada.")
    public ResponseEntity<List<Cita>> listarCitasPorMascota(@PathVariable Long mascotaId) {
        List<Cita> citas = citaService.listarCitasPorMascota(mascotaId);
        return ResponseEntity.ok(citas);
    }

    @GetMapping("/veterinario/{veterinarioId}")
    @Operation(summary = "Lista las citas para un veterinario específico.")
    @ApiResponse(responseCode = "200", description = "Citas obtenidas.", content= @Content(array= @ArraySchema(schema= @Schema(implementation= Cita.class))))
    @ApiResponse(responseCode = "404", description = "Veterinario no encontrado.")
    public ResponseEntity<List<Cita>> listarCitasPorVeterinario(@PathVariable Long veterinarioId) {
        List<Cita> citas = citaService.listarCitasPorVeterinario(veterinarioId);
        return ResponseEntity.ok(citas);
    }

    @GetMapping("/entre-fechas")
    @Operation(summary = "Lista las citas entre dos fechas específicas.")
    @ApiResponse(responseCode = "200", description = "Citas obtenidas.", content= @Content(array= @ArraySchema(schema= @Schema(implementation= Cita.class))))
    public ResponseEntity<List<Cita>> listarCitasEntreFechas(
            @RequestParam String inicio,
            @RequestParam String fin) {
        LocalDateTime inicioParsed = LocalDateTime.parse(inicio);
        LocalDateTime finParsed = LocalDateTime.parse(fin);
        List<Cita> citas = citaService.listarCitasEntreFechas(inicioParsed, finParsed);
        return ResponseEntity.ok(citas);
    }
}
