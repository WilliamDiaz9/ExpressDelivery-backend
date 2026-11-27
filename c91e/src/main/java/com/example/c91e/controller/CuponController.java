package com.example.c91e.controller;

import com.example.c91e.dto.CuponPeticion;
import com.example.c91e.entity.Cupon;
import com.example.c91e.service.CuponService;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cupones")
@SecurityRequirement(name = "bearer")
@Tag(name = "Cupones", description = "Validar un cupon requiere sesion; administrarlos es solo para Administrador")
public class CuponController {

    @Autowired
    private CuponService servicio;

    @GetMapping
    @Operation(summary = "Listar los cupones")
    public ResponseEntity<List<Cupon>> listar() {
        return ResponseEntity.ok(servicio.listar());
    }

    @GetMapping("/{codigo}")
    @Operation(summary = "Validar un cupon por codigo")
    public ResponseEntity<Cupon> buscar(@PathVariable String codigo) {
        return ResponseEntity.ok(servicio.buscar(codigo));
    }

    @PostMapping
    @Operation(summary = "Crear un cupon")
    public ResponseEntity<Cupon> crear(@Valid @RequestBody CuponPeticion peticion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(peticion));
    }

    @DeleteMapping("/{codigo}")
    @Operation(summary = "Eliminar un cupon")
    public ResponseEntity<Void> eliminar(@PathVariable String codigo) {
        servicio.eliminar(codigo);
        return ResponseEntity.noContent().build();
    }
}
