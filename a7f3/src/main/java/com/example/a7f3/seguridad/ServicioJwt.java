package com.example.a7f3.seguridad;

import com.example.a7f3.entity.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ServicioJwt {

    private static final String EMISOR = "ed";

    @Value("${jwt.secret}")
    private String secreto;

    @Value("${jwt.acceso-minutos}")
    private long accesoMinutos;

    @Value("${jwt.refresco-dias}")
    private long refrescoDias;

    private SecretKey clave;

    @PostConstruct
    void iniciar() {
        clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
    }

    public long segundosAcceso() {
        return accesoMinutos * 60;
    }

    public String generarAcceso(Usuario usuario) {
        return construir(usuario, "acceso", accesoMinutos * 60_000L);
    }

    public String generarRefresco(Usuario usuario) {
        return construir(usuario, "refresco", refrescoDias * 24L * 60L * 60_000L);
    }

    private String construir(Usuario usuario, String tipo, long duracionMs) {
        Date ahora = new Date();
        return Jwts.builder()
                .issuer(EMISOR)
                .subject(usuario.getRun())
                .claim("correo", usuario.getCorreo())
                .claim("nombre", usuario.getNombre())
                .claim("rol", usuario.getTipoUsuario())
                .claim("tipo", tipo)
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + duracionMs))
                .signWith(clave)
                .compact();
    }

    public Claims leer(String token) {
        return Jwts.parser()
                .verifyWith(clave)
                .requireIssuer(EMISOR)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
