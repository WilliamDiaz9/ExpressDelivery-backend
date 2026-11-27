package com.example.c91e.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public record PedidoPeticion(
        @NotBlank(message = "La direccion de entrega es obligatoria")
        @Size(max = 300, message = "La direccion no puede superar los 300 caracteres")
        String direccion,
        String cupon,
        @NotEmpty(message = "El pedido debe tener al menos un producto")
        @Valid
        List<ItemPeticion> items) {
}
