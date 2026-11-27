package com.example.c91e.dto;

import jakarta.validation.constraints.NotBlank;

public record EstadoPeticion(@NotBlank(message = "El estado es obligatorio") String estado) {
}
