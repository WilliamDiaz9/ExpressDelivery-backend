package com.example.c91e.controller;

import com.example.c91e.dto.ProductoPeticion;
import com.example.c91e.entity.Producto;
import com.example.c91e.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/productos")
@Tag(name = "Productos", description = "Catalogo publico; crear, editar y eliminar requiere Administrador o Vendedor")
public class ProductoController {

    @Autowired
    private ProductoService servicio;

    @GetMapping
    @Operation(summary = "Listar el catalogo")
    public ResponseEntity<List<Producto>> listar() {
        return ResponseEntity.ok(servicio.listar());
    }

    @GetMapping("/{codigo}")
    @Operation(summary = "Buscar un producto por codigo")
    public ResponseEntity<Producto> buscar(@PathVariable String codigo) {
        return ResponseEntity.ok(servicio.buscar(codigo));
    }

    @PostMapping
    @SecurityRequirement(name = "bearer")
    @Operation(summary = "Crear un producto")
    public ResponseEntity<Producto> crear(@Valid @RequestBody ProductoPeticion peticion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(peticion));
    }

    @PutMapping("/{codigo}")
    @SecurityRequirement(name = "bearer")
    @Operation(summary = "Actualizar un producto")
    public ResponseEntity<Producto> actualizar(@PathVariable String codigo, @Valid @RequestBody ProductoPeticion peticion) {
        return ResponseEntity.ok(servicio.actualizar(codigo, peticion));
    }

    @DeleteMapping("/{codigo}")
    @SecurityRequirement(name = "bearer")
    @Operation(summary = "Eliminar un producto")
    public ResponseEntity<Void> eliminar(@PathVariable String codigo) {
        servicio.eliminar(codigo);
        return ResponseEntity.noContent().build();
    }
}
