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
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping(value="/api/productos", produces = MediaTypes.HAL_JSON_VALUE)
@Tag(name = "Producto", description = "Administración de productos disponibles para la venta.")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @PostMapping
    @Operation(summary = "Agrega un nuevo producto.")
    @ApiResponse(responseCode = "200", description = "Producto agregado.", content= @Content(schema= @Schema(implementation= Producto.class)))
    @ApiResponse(responseCode = "400", description = "Datos inválidos.")
    public ResponseEntity<Producto> agregarProducto(@RequestBody Producto producto) {
        Producto nuevoProducto = productoService.agregarProducto(producto);
        return ResponseEntity.ok(nuevoProducto);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene un producto específico.")
    @ApiResponse(responseCode = "200", description = "Producto obtenido.", content= @Content(schema= @Schema(implementation= Producto.class)))
    @ApiResponse(responseCode = "404", description = "Producto no encontrado.")
    public ResponseEntity<Producto> obtenerProductoPorId(@PathVariable Long id) {
        return productoService.obtenerProductoPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza un producto específico.")
    @ApiResponse(responseCode = "200", description = "Producto actualizado.", content= @Content(schema= @Schema(implementation= Producto.class)))
    @ApiResponse(responseCode = "404", description = "Producto no encontrado.")
    public ResponseEntity<Producto> actualizarProducto(@PathVariable Long id, @RequestBody Producto producto) {
        Producto productoActualizado = productoService.actualizarProducto(id, producto);
        return ResponseEntity.ok(productoActualizado);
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
    public ResponseEntity<List<Producto>> listarProductos() {
        List<Producto> productos = productoService.listarProductos();
        return ResponseEntity.ok(productos);
    }

    @GetMapping("/categoria")
    @Operation(summary = "Lista los productos de una categoría específica.")
    @ApiResponse(responseCode = "200", description = "Productos obtenidos.", content= @Content(array= @ArraySchema(schema= @Schema(implementation= Producto.class))))
    @ApiResponse(responseCode = "404", description = "No se encontraron productos.")
    public ResponseEntity<List<Producto>> listarProductosPorCategoria(@RequestParam String categoria) {
        List<Producto> productos = productoService.listarProductosPorCategoria(categoria);
        return ResponseEntity.ok(productos);
    }

    @GetMapping("/stock-bajo")
    @Operation(summary = "Lista los productos con stock bajo.")
    @ApiResponse(responseCode = "200", description = "Productos obtenidos.", content= @Content(array= @ArraySchema(schema= @Schema(implementation= Producto.class))))
    @ApiResponse(responseCode = "404", description = "No se encontraron productos.")
    public ResponseEntity<List<Producto>> listarProductosConStockBajo(@RequestParam Integer cantidad) {
        List<Producto> productos = productoService.listarProductosConStockBajo(cantidad);
        return ResponseEntity.ok(productos);
    }
}
