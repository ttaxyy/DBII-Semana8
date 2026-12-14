package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.service.UsuarioService;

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
@RequestMapping(value="/api/usuarios", produces = MediaTypes.HAL_JSON_VALUE)
@Tag(name = "Usuario", description = "Gestión de usuarios.")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @PostMapping(value="/registro", consumes= MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary="Registra un nuevo usuario.")
    @ApiResponse(responseCode = "201", description = "Usuario registrado.", content= @Content(schema= @Schema(implementation= Usuario.class)))
    public ResponseEntity<EntityModel<Usuario>> registrarUsuario(@RequestBody Usuario usuario) {
        Usuario nuevoUsuario = usuarioService.registrarUsuario(usuario);
        EntityModel<Usuario> recurso = conEnlaces(nuevoUsuario);
        return ResponseEntity.created(recurso.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(recurso);
    }

    @GetMapping("/{id}")
    @Operation(summary="Obtiene un usuario específico.")
    @ApiResponse(responseCode = "200", description = "Usuario obtenido.", content= @Content(schema= @Schema(implementation= Usuario.class)))
    @ApiResponse(responseCode = "404", description = "Usuario no encontrado.")
    public ResponseEntity<EntityModel<Usuario>> obtenerUsuarioPorId(@PathVariable Long id) {
        return usuarioService.obtenerUsuarioPorId(id)
                .map(this::conEnlaces)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    @Operation(summary="Actualiza un usuario específico.")
    @ApiResponse(responseCode = "200", description = "Usuario actualizado.", content= @Content(schema= @Schema(implementation= Usuario.class)))
    @ApiResponse(responseCode = "404", description = "Usuario no encontrado.")
    public ResponseEntity<EntityModel<Usuario>> actualizarUsuario(
            @PathVariable Long id, @RequestBody Usuario usuario) {
        Usuario usuarioActualizado = usuarioService.actualizarUsuario(id, usuario);
        return ResponseEntity.ok(conEnlaces(usuarioActualizado));
    }

    @DeleteMapping("/{id}")
    @Operation(summary="Elimina un usuario específico.")
    @ApiResponse(responseCode = "204", description = "Usuario eliminado.")
    public ResponseEntity<Void> eliminarUsuario(@PathVariable Long id) {
        usuarioService.eliminarUsuario(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Operation(summary="Lista todos los usuarios.")
    @ApiResponse(responseCode = "200", description = "Listado obtenido.", content= @Content(array= @ArraySchema(schema= @Schema(implementation= Usuario.class))))
    public CollectionModel<EntityModel<Usuario>> listarUsuarios() {
        List<Usuario> usuarios = usuarioService.listarUsuarios();
        return CollectionModel.of(
                usuarios.stream().map(this::conEnlaces).toList(),
                linkTo(methodOn(UsuarioController.class).listarUsuarios()).withSelfRel(),
                linkTo(methodOn(UsuarioController.class).registrarUsuario(null)).withRel("registrar-usuario"));
    }

    private EntityModel<Usuario> conEnlaces(Usuario usuario) {
        return EntityModel.of(
                usuario,
                linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(usuario.getId())).withSelfRel(),
                linkTo(methodOn(MascotaController.class).listarMascotasPorPropietario(usuario.getId())).withRel("mascotas"),
                linkTo(methodOn(NotificacionController.class).listarNotificacionesPorUsuario(usuario.getId())).withRel("notificaciones"));
    }
}
