package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.service.VentaService;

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
@RequestMapping(value="/api/ventas", produces = MediaTypes.HAL_JSON_VALUE)
@Tag(name = "Venta", description = "Registro de ventas y detalles asociados.")
public class VentaController {

    @Autowired
    private VentaService ventaService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary="Realiza una venta.")
    @ApiResponse(responseCode = "201", description = "Venta realizada.", content= @Content(schema= @Schema(implementation= Venta.class)))
    public ResponseEntity<EntityModel<Venta>> realizarVenta(
            @RequestParam Long usuarioId,
            @RequestBody List<Long> productosIds) {
        Venta nuevaVenta = ventaService.realizarVenta(usuarioId, productosIds);
        EntityModel<Venta> recurso = conEnlaces(nuevaVenta);
        return ResponseEntity.created(recurso.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(recurso);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene una venta específica.")
    @ApiResponse(responseCode = "200", description = "Venta obtenida.", content= @Content(schema= @Schema(implementation= Venta.class)))
    @ApiResponse(responseCode = "404", description = "No se encontró la venta.")
    public ResponseEntity<EntityModel<Venta>> obtenerVentaPorId(@PathVariable Long id) {
        return ventaService.obtenerVentaPorId(id)
                .map(this::conEnlaces)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(summary = "Lista las ventas realizadas por un usuario específico.")
    @ApiResponse(responseCode = "200", description = "Listado obtenido.", content= @Content(array= @ArraySchema(schema= @Schema(implementation= Venta.class))))
    @ApiResponse(responseCode = "404", description = "No se encontraron ventas.")
    public CollectionModel<EntityModel<Venta>> listarVentasPorUsuario(@PathVariable Long usuarioId) {
        List<EntityModel<Venta>> ventas = ventaService.listarVentasPorUsuario(usuarioId).stream().map(this::conEnlaces).toList();
        return CollectionModel.of(ventas,
                linkTo(methodOn(VentaController.class).listarVentasPorUsuario(usuarioId)).withSelfRel(),
                linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(usuarioId)).withRel("usuario"));
    }

    @GetMapping
    @Operation(summary="Lista todas las ventas.")
    @ApiResponse(responseCode = "200", description = "Listado obtenido.", content= @Content(array= @ArraySchema(schema= @Schema(implementation= Venta.class))))
    @ApiResponse(responseCode = "404", description = "No se encontraron ventas.")
    public CollectionModel<EntityModel<Venta>> listarTodasLasVentas() {
        List<EntityModel<Venta>> ventas = ventaService.listarTodasLasVentas().stream().map(this::conEnlaces).toList();
        return CollectionModel.of(ventas,
                linkTo(methodOn(VentaController.class).listarTodasLasVentas()).withSelfRel(),
                linkTo(methodOn(VentaController.class).realizarVenta(null, null)).withRel("realizar-venta"));
    }

    private EntityModel<Venta> conEnlaces(Venta venta) {
        EntityModel<Venta> recurso =  EntityModel.of(venta,
                linkTo(methodOn(VentaController.class).obtenerVentaPorId(venta.getId())).withSelfRel(),
                linkTo(methodOn(VentaController.class).listarTodasLasVentas()).withRel("ventas"),
                linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(venta.getUsuario().getId())).withRel("usuario")
            );
        return recurso;
    }
}
