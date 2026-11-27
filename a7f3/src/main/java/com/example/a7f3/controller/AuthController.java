package com.example.a7f3.controller;

import com.example.a7f3.dto.LoginPeticion;
import com.example.a7f3.dto.RefrescarPeticion;
import com.example.a7f3.dto.TokenRespuesta;
import com.example.a7f3.dto.UsuarioPeticion;
import com.example.a7f3.dto.UsuarioRespuesta;
import com.example.a7f3.service.AuthService;
import com.example.a7f3.service.UsuarioService;
import com.example.a7f3.util.Roles;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticacion", description = "Registro, inicio de sesion y renovacion de tokens JWT")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private UsuarioService usuarioService;

    @PostMapping("/register")
    @Operation(summary = "Registrar un cliente nuevo")
    public ResponseEntity<UsuarioRespuesta> registrar(@Valid @RequestBody UsuarioPeticion peticion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.crear(peticion, Roles.CLIENTE));
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesion y obtener los tokens")
    public ResponseEntity<TokenRespuesta> login(@Valid @RequestBody LoginPeticion peticion) {
        return ResponseEntity.ok(authService.login(peticion));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar el token de acceso con el token de renovacion")
    public ResponseEntity<TokenRespuesta> refrescar(@Valid @RequestBody RefrescarPeticion peticion) {
        return ResponseEntity.ok(authService.refrescar(peticion.refreshToken()));
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "bearer")
    @Operation(summary = "Datos del usuario que inicio sesion")
    public ResponseEntity<UsuarioRespuesta> yo(Authentication autenticacion) {
        return ResponseEntity.ok(usuarioService.buscar(autenticacion.getName()));
    }
}
