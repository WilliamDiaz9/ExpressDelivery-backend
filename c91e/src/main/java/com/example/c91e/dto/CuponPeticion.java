package com.example.c91e.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CuponPeticion(
        @NotBlank(message = "El codigo es obligatorio")
        @Size(max = 20, message = "El codigo es demasiado largo")
        String codigo,
        @DecimalMin(value = "0.01", message = "El descuento debe ser mayor a 0")
        @DecimalMax(value = "1.0", message = "El descuento no puede superar 1")
        double descuento,
        @Size(max = 200, message = "La descripcion es demasiado larga")
        String descripcion) {
}
