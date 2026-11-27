package com.example.c91e.seguridad;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ServicioJwt {

    @Value("${jwt.secret}")
    private String secreto;

    private SecretKey clave;

    @PostConstruct
    void iniciar() {
        clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
    }

    public Claims leer(String token) {
        return Jwts.parser()
                .verifyWith(clave)
                .requireIssuer("ed")
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
