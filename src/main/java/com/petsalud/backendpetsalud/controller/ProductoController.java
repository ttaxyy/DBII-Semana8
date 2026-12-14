package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.service.ProductoService;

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
@RequestMapping(value="/api/productos", produces = MediaTypes.HAL_JSON_VALUE)
@Tag(name = "Producto", description = "Administración de productos disponibles para la venta.")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Agrega un nuevo producto.")
    @ApiResponse(responseCode = "200", description = "Producto agregado.", content= @Content(schema= @Schema(implementation= Producto.class)))
    @ApiResponse(responseCode = "400", description = "Datos inválidos.")
    public ResponseEntity<EntityModel<Producto>> agregarProducto(@RequestBody Producto producto) {
        Producto nuevoProducto = productoService.agregarProducto(producto);
        EntityModel<Producto> recurso = conEnlaces(nuevoProducto);
        return ResponseEntity.created(recurso.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(recurso);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene un producto específico.")
    @ApiResponse(responseCode = "200", description = "Producto obtenido.", content= @Content(schema= @Schema(implementation= Producto.class)))
    @ApiResponse(responseCode = "404", description = "Producto no encontrado.")
    public ResponseEntity<EntityModel<Producto>> obtenerProductoPorId(@PathVariable Long id) {
        return productoService.obtenerProductoPorId(id)
                .map(this::conEnlaces)     
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza un producto específico.")
    @ApiResponse(responseCode = "200", description = "Producto actualizado.", content= @Content(schema= @Schema(implementation= Producto.class)))
    @ApiResponse(responseCode = "404", description = "Producto no encontrado.")
    public ResponseEntity<EntityModel<Producto>> actualizarProducto(@PathVariable Long id, @RequestBody Producto producto) {
        Producto productoActualizado = productoService.actualizarProducto(id, producto);
        EntityModel<Producto> recurso = conEnlaces(productoActualizado);
        return ResponseEntity.ok(recurso);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina un producto específico.")
    @ApiResponse(responseCode = "204", description = "Producto eliminado.")
    public ResponseEntity<Void> eliminarProducto(@PathVariable Long id) {
        productoService.eliminarProducto(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Operation(summary = "Lista todos los productos.")
    @ApiResponse(responseCode = "200", description = "Listado obtenido.", content= @Content(array= @ArraySchema(schema= @Schema(implementation= Producto.class))))
    @ApiResponse(responseCode = "404", description = "No se encontraron productos.")
    public CollectionModel<EntityModel<Producto>> listarProductos() {
        List<EntityModel<Producto>> productos = productoService.listarProductos().stream().map(this::conEnlaces).toList();
        return CollectionModel.of(productos,
                linkTo(methodOn(ProductoController.class).listarProductos()).withSelfRel(),
                linkTo(methodOn(ProductoController.class).agregarProducto(null)).withRel("crear-producto"));
    }

    @GetMapping("/categoria")
    @Operation(summary = "Lista los productos de una categoría específica.")
    @ApiResponse(responseCode = "200", description = "Productos obtenidos.", content= @Content(array= @ArraySchema(schema= @Schema(implementation= Producto.class))))
    @ApiResponse(responseCode = "404", description = "No se encontraron productos.")
    public CollectionModel<EntityModel<Producto>> listarProductosPorCategoria(@RequestParam String categoria) {
        List<EntityModel<Producto>> productos = productoService.listarProductosPorCategoria(categoria).stream().map(this::conEnlaces).toList();
        return CollectionModel.of(productos,
                linkTo(methodOn(ProductoController.class).listarProductosPorCategoria(categoria)).withSelfRel()
            );
    }

    @GetMapping("/stock-bajo")
    @Operation(summary = "Lista los productos con stock bajo.")
    @ApiResponse(responseCode = "200", description = "Productos obtenidos.", content= @Content(array= @ArraySchema(schema= @Schema(implementation= Producto.class))))
    @ApiResponse(responseCode = "404", description = "No se encontraron productos.")
    public CollectionModel<EntityModel<Producto>> listarProductosConStockBajo(@RequestParam Integer cantidad) {
        List<EntityModel<Producto>> productos = productoService.listarProductosConStockBajo(cantidad).stream().map(this::conEnlaces).toList();
        return CollectionModel.of(productos,
                linkTo(methodOn(ProductoController.class).listarProductosConStockBajo(cantidad)).withSelfRel());
    }

    private EntityModel<Producto> conEnlaces(Producto producto) {
    return EntityModel.of(producto,
        linkTo(methodOn(ProductoController.class).obtenerProductoPorId(producto.getId())).withSelfRel(),
        linkTo(methodOn(ProductoController.class).listarProductosPorCategoria(producto.getCategoria())).withSelfRel(),
        linkTo(methodOn(ProductoController.class).listarProductosConStockBajo(producto.getStock())).withSelfRel(),
        linkTo(methodOn(ProductoController.class).listarProductos()).withRel("productos")
    );
    }
}
