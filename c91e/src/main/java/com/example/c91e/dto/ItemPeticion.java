package com.example.c91e.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record ItemPeticion(
        @NotBlank(message = "El codigo del producto es obligatorio") String codigoProducto,
        @Min(value = 1, message = "La cantidad debe ser al menos 1") int cantidad) {
}
