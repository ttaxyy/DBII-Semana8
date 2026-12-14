package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Notificacion;
import com.petsalud.backendpetsalud.service.NotificacionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping(value="/api/notificaciones", produces = MediaTypes.HAL_JSON_VALUE)
@Tag(name = "Notificación", description = "Gestión de notificaciones.")
public class NotificacionController {

    @Autowired
    private NotificacionService notificacionService;

    @PostMapping(value="/usuario/{usuarioId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary="Envía una notificación.")
    @ApiResponse(responseCode = "201", description = "Notificación enviada.", content= @Content(schema= @Schema(implementation= Notificacion.class)))
    public ResponseEntity<Notificacion> enviarNotificacion(@PathVariable Long usuarioId, @RequestBody Notificacion notificacion) {
        Notificacion nuevaNotificacion = notificacionService.enviarNotificacion(usuarioId, notificacion);
        return ResponseEntity.ok(nuevaNotificacion);
    }

    @GetMapping("/{id}")
    @Operation(summary="Obtiene una notificación específica.")
    @ApiResponse(responseCode = "200", description = "Notificación obtenida.", content= @Content(schema= @Schema(implementation= Notificacion.class)))
    @ApiResponse(responseCode = "404", description = "Notificación no encontrada.")
    public ResponseEntity<Notificacion> obtenerNotificacionPorId(@PathVariable Long id) {
        return notificacionService.obtenerNotificacionPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(summary="Lista las notificaciones por usuario.")
    @ApiResponse(responseCode = "200", description = "Notificaciones obtenidas.", content= @Content(array= @ArraySchema(schema= @Schema(implementation= Notificacion.class))))
    public ResponseEntity<List<Notificacion>> listarNotificacionesPorUsuario(@PathVariable Long usuarioId) {
        List<Notificacion> notificaciones = notificacionService.listarNotificacionesPorUsuario(usuarioId);
        return ResponseEntity.ok(notificaciones);
    }

    @GetMapping("/usuario/{usuarioId}/no-leidas")
    @Operation(summary="Lista las notificaciones no leídas de un usuario.")
    @ApiResponse(responseCode = "200", description = "Notificaciones obtenidas.", content= @Content(array= @ArraySchema(schema= @Schema(implementation= Notificacion.class))))
    public ResponseEntity<List<Notificacion>> listarNotificacionesNoLeidas(@PathVariable Long usuarioId) {
        List<Notificacion> notificaciones = notificacionService.listarNotificacionesNoLeidas(usuarioId);
        return ResponseEntity.ok(notificaciones);
    }

    @PutMapping("/{id}/leida")
    @Operation(summary="Marca una notificación como leída.")
    @ApiResponse(responseCode = "200", description = "Notificación actualizada.", content= @Content(schema= @Schema(implementation= Notificacion.class)))
    public ResponseEntity<Void> marcarComoLeida(@PathVariable Long id) {
        notificacionService.marcarComoLeida(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina una notificación.")
    @ApiResponse(responseCode = "204", description = "Notificación eliminada.")
    public ResponseEntity<Void> eliminarNotificacion(@PathVariable Long id) {
        notificacionService.eliminarNotificacion(id);
        return ResponseEntity.noContent().build();
    }
}
