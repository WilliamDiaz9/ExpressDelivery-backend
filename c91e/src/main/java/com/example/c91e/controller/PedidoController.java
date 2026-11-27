package com.example.c91e.controller;

import com.example.c91e.dto.EstadoPeticion;
import com.example.c91e.dto.PedidoPeticion;
import com.example.c91e.dto.PedidoRespuesta;
import com.example.c91e.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pedidos")
@SecurityRequirement(name = "bearer")
@Tag(name = "Pedidos", description = "Compras de los clientes y gestion de pedidos para Administrador y Vendedor")
public class PedidoController {

    @Autowired
    private PedidoService servicio;

    private boolean esPersonal(Authentication a) {
        return a.getAuthorities().stream().noneMatch(g ->
                g.getAuthority().equals("ROLE_ADMINISTRADOR") || g.getAuthority().equals("ROLE_VENDEDOR"));
    }

    @PostMapping
    @Operation(summary = "Crear un pedido con los productos del carrito")
    public ResponseEntity<PedidoRespuesta> crear(@Valid @RequestBody PedidoPeticion peticion, Authentication a) {
        String nombre = a.getDetails() == null ? null : a.getDetails().toString();
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(peticion, a.getName(), nombre));
    }

    @GetMapping("/mios")
    @Operation(summary = "Listar los pedidos del usuario con sesion")
    public ResponseEntity<List<PedidoRespuesta>> mios(Authentication a) {
        return ResponseEntity.ok(servicio.listarDe(a.getName()));
    }

    @GetMapping
    @Operation(summary = "Listar todos los pedidos (Administrador o Vendedor)")
    public ResponseEntity<List<PedidoRespuesta>> todos() {
        return ResponseEntity.ok(servicio.listarTodos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver el detalle de un pedido")
    public ResponseEntity<PedidoRespuesta> buscar(@PathVariable Long id, Authentication a) {
        return ResponseEntity.ok(servicio.buscar(id, a.getName(), esPersonal(a)));
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Cambiar el estado de un pedido (Administrador o Vendedor)")
    public ResponseEntity<PedidoRespuesta> estado(@PathVariable Long id, @Valid @RequestBody EstadoPeticion peticion) {
        return ResponseEntity.ok(servicio.cambiarEstado(id, peticion.estado()));
    }

    @PatchMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar un pedido propio que aun este Solicitado")
    public ResponseEntity<PedidoRespuesta> cancelar(@PathVariable Long id, Authentication a) {
        return ResponseEntity.ok(servicio.cancelarPropio(id, a.getName()));
    }
}
