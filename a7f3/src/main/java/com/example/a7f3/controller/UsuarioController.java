package com.example.a7f3.controller;

import com.example.a7f3.dto.UsuarioPeticion;
import com.example.a7f3.dto.UsuarioRespuesta;
import com.example.a7f3.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/usuarios")
@SecurityRequirement(name = "bearer")
@Tag(name = "Usuarios", description = "Mantenedor de usuarios, solo para el perfil Administrador")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping
    @Operation(summary = "Listar todos los usuarios")
    public ResponseEntity<List<UsuarioRespuesta>> listar() {
        return ResponseEntity.ok(usuarioService.listar());
    }

    @GetMapping("/{run}")
    @Operation(summary = "Buscar un usuario por RUN")
    public ResponseEntity<UsuarioRespuesta> buscar(@PathVariable String run) {
        return ResponseEntity.ok(usuarioService.buscar(run));
    }

    @PostMapping
    @Operation(summary = "Crear un usuario con el perfil indicado")
    public ResponseEntity<UsuarioRespuesta> crear(@Valid @RequestBody UsuarioPeticion peticion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.crear(peticion, null));
    }

    @PutMapping("/{run}")
    @Operation(summary = "Actualizar los datos de un usuario")
    public ResponseEntity<UsuarioRespuesta> actualizar(@PathVariable String run, @Valid @RequestBody UsuarioPeticion peticion) {
        return ResponseEntity.ok(usuarioService.actualizar(run, peticion));
    }

    @DeleteMapping("/{run}")
    @Operation(summary = "Eliminar un usuario")
    public ResponseEntity<Void> eliminar(@PathVariable String run, Authentication autenticacion) {
        usuarioService.eliminar(run, autenticacion.getName());
        return ResponseEntity.noContent().build();
    }
}
