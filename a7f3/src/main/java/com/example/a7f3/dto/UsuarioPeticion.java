package com.example.a7f3.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UsuarioPeticion(
        @NotBlank(message = "El RUN es obligatorio")
        @Size(max = 12, message = "El RUN es demasiado largo")
        String run,
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
        String nombre,
        @NotBlank(message = "Los apellidos son obligatorios")
        @Size(max = 100, message = "Los apellidos no pueden superar los 100 caracteres")
        String apellidos,
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato valido")
        @Size(max = 100, message = "El correo no puede superar los 100 caracteres")
        String correo,
        @Pattern(regexp = "^$|^\\d{4}-\\d{2}-\\d{2}$", message = "La fecha debe tener el formato AAAA-MM-DD")
        String fechaNacimiento,
        String tipoUsuario,
        @NotBlank(message = "La region es obligatoria")
        @Size(max = 80, message = "La region es demasiado larga")
        String region,
        @NotBlank(message = "La comuna es obligatoria")
        @Size(max = 80, message = "La comuna es demasiado larga")
        String comuna,
        @NotBlank(message = "La direccion es obligatoria")
        @Size(max = 300, message = "La direccion no puede superar los 300 caracteres")
        String direccion,
        @Size(min = 4, max = 10, message = "La contrasena debe tener entre 4 y 10 caracteres")
        String password) {
}
