package com.example.a7f3.dto;

public record TokenRespuesta(String token, String refreshToken, long expiraEn, UsuarioRespuesta usuario) {
}
