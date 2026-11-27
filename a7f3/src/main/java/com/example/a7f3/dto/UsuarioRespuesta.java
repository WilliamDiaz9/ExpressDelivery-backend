package com.example.a7f3.dto;

import com.example.a7f3.entity.Usuario;

public record UsuarioRespuesta(
        String run,
        String nombre,
        String apellidos,
        String correo,
        String fechaNacimiento,
        String tipoUsuario,
        String region,
        String comuna,
        String direccion) {

    public static UsuarioRespuesta desde(Usuario u) {
        return new UsuarioRespuesta(
                u.getRun(),
                u.getNombre(),
                u.getApellidos(),
                u.getCorreo(),
                u.getFechaNacimiento() == null ? "" : u.getFechaNacimiento(),
                u.getTipoUsuario(),
                u.getRegion(),
                u.getComuna(),
                u.getDireccion());
    }
}
