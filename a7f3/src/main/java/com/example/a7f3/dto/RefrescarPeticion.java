package com.example.a7f3.dto;

import jakarta.validation.constraints.NotBlank;

public record RefrescarPeticion(@NotBlank(message = "El token de renovacion es obligatorio") String refreshToken) {
}
