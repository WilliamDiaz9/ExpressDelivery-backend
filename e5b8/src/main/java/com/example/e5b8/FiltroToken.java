package com.example.e5b8;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class FiltroToken implements GlobalFilter, Ordered {

    @Value("${jwt.secret}")
    private String secreto;

    private SecretKey clave;

    @PostConstruct
    void iniciar() {
        clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String cabecera = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (cabecera == null || !cabecera.startsWith("Bearer ")) {
            return chain.filter(exchange);
        }
        try {
            Jwts.parser()
                    .verifyWith(clave)
                    .requireIssuer("ed")
                    .build()
                    .parseSignedClaims(cabecera.substring(7));
            return chain.filter(exchange);
        } catch (JwtException | IllegalArgumentException e) {
            ServerHttpResponse respuesta = exchange.getResponse();
            respuesta.setStatusCode(HttpStatus.UNAUTHORIZED);
            respuesta.getHeaders().setContentType(MediaType.APPLICATION_JSON);
            byte[] cuerpo = "{\"estado\":401,\"error\":\"El token no es valido o ya expiro.\"}".getBytes(StandardCharsets.UTF_8);
            return respuesta.writeWith(Mono.just(respuesta.bufferFactory().wrap(cuerpo)));
        }
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
