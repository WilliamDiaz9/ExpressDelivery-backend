package com.example.a7f3.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginPeticion(
        @NotBlank(message = "El correo es obligatorio") String correo,
        @NotBlank(message = "La contrasena es obligatoria") String password) {
}
