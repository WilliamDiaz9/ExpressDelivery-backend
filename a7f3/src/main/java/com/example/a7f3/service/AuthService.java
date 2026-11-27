package com.example.a7f3.service;

import com.example.a7f3.dto.LoginPeticion;
import com.example.a7f3.dto.TokenRespuesta;
import com.example.a7f3.dto.UsuarioRespuesta;
import com.example.a7f3.entity.Usuario;
import com.example.a7f3.exception.CredencialesInvalidasException;
import com.example.a7f3.repository.UsuarioRepository;
import com.example.a7f3.seguridad.ServicioJwt;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UsuarioRepository repositorio;

    @Autowired
    private PasswordEncoder codificador;

    @Autowired
    private ServicioJwt servicioJwt;

    public TokenRespuesta login(LoginPeticion p) {
        Usuario usuario = repositorio.findByCorreoIgnoreCase(p.correo().trim())
                .orElseThrow(CredencialesInvalidasException::new);
        if (!codificador.matches(p.password(), usuario.getClave())) {
            throw new CredencialesInvalidasException();
        }
        return emitir(usuario);
    }

    public TokenRespuesta refrescar(String tokenRefresco) {
        Claims datos;
        try {
            datos = servicioJwt.leer(tokenRefresco);
        } catch (JwtException | IllegalArgumentException e) {
            throw new CredencialesInvalidasException("La sesion expiro. Inicia sesion nuevamente.");
        }
        if (!"refresco".equals(datos.get("tipo", String.class))) {
            throw new CredencialesInvalidasException("El token entregado no sirve para renovar la sesion.");
        }
        Usuario usuario = repositorio.findByRun(datos.getSubject())
                .orElseThrow(() -> new CredencialesInvalidasException("El usuario de la sesion ya no existe."));
        return emitir(usuario);
    }

    private TokenRespuesta emitir(Usuario usuario) {
        return new TokenRespuesta(
                servicioJwt.generarAcceso(usuario),
                servicioJwt.generarRefresco(usuario),
                servicioJwt.segundosAcceso(),
                UsuarioRespuesta.desde(usuario));
    }
}
