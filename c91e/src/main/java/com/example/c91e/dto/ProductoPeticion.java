package com.example.c91e.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProductoPeticion(
        @NotBlank(message = "El codigo es obligatorio")
        @Size(min = 3, max = 20, message = "El codigo debe tener entre 3 y 20 caracteres")
        String codigo,
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String nombre,
        @Size(max = 500, message = "La descripcion no puede superar los 500 caracteres")
        String descripcion,
        @Min(value = 0, message = "El precio no puede ser negativo")
        int precio,
        @Min(value = 0, message = "El stock no puede ser negativo")
        int stock,
        @Min(value = 0, message = "El stock critico no puede ser negativo")
        int stockCritico,
        @NotBlank(message = "La categoria es obligatoria")
        @Size(max = 20, message = "La categoria es demasiado larga")
        String categoria,
        @Size(max = 200, message = "La imagen es demasiado larga")
        String imagen) {
}
