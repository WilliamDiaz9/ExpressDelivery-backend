package com.example.a7f3.service;

import com.example.a7f3.dto.UsuarioPeticion;
import com.example.a7f3.dto.UsuarioRespuesta;
import com.example.a7f3.entity.Usuario;
import com.example.a7f3.exception.ConflictoException;
import com.example.a7f3.exception.DatosInvalidosException;
import com.example.a7f3.exception.RecursoNoEncontradoException;
import com.example.a7f3.repository.UsuarioRepository;
import com.example.a7f3.util.Roles;
import com.example.a7f3.util.ValidadorRun;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository repositorio;

    @Autowired
    private PasswordEncoder codificador;

    public List<UsuarioRespuesta> listar() {
        return repositorio.findAll().stream().map(UsuarioRespuesta::desde).toList();
    }

    public UsuarioRespuesta buscar(String run) {
        return UsuarioRespuesta.desde(obtener(run));
    }

    public Usuario obtener(String run) {
        return repositorio.findByRun(normalizarRun(run))
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un usuario con RUN " + run));
    }

    @Transactional
    public UsuarioRespuesta crear(UsuarioPeticion p, String tipoForzado) {
        String run = normalizarRun(p.run());
        String correo = p.correo().trim().toLowerCase();
        validarRun(run);
        if (p.password() == null || p.password().isBlank()) {
            throw new DatosInvalidosException("password", "La contrasena es obligatoria.");
        }
        String tipo = tipoForzado != null ? tipoForzado : p.tipoUsuario();
        validarTipo(tipo);
        if (repositorio.existsByRun(run)) {
            throw new ConflictoException("run", "Ya existe un usuario registrado con este RUN.");
        }
        if (repositorio.existsByCorreoIgnoreCase(correo)) {
            throw new ConflictoException("correo", "Ya existe un usuario registrado con este correo.");
        }
        Usuario usuario = new Usuario();
        copiar(usuario, p, run, correo, tipo);
        usuario.setClave(codificador.encode(p.password()));
        return UsuarioRespuesta.desde(repositorio.save(usuario));
    }

    @Transactional
    public UsuarioRespuesta actualizar(String runOriginal, UsuarioPeticion p) {
        Usuario usuario = obtener(runOriginal);
        String run = normalizarRun(p.run());
        String correo = p.correo().trim().toLowerCase();
        validarRun(run);
        validarTipo(p.tipoUsuario());
        if (!run.equals(usuario.getRun()) && repositorio.existsByRun(run)) {
            throw new ConflictoException("run", "Ya existe un usuario registrado con este RUN.");
        }
        if (!correo.equalsIgnoreCase(usuario.getCorreo()) && repositorio.existsByCorreoIgnoreCase(correo)) {
            throw new ConflictoException("correo", "Ya existe un usuario registrado con este correo.");
        }
        boolean eraAdmin = Roles.ADMINISTRADOR.equals(usuario.getTipoUsuario());
        if (eraAdmin && !Roles.ADMINISTRADOR.equals(p.tipoUsuario())
                && repositorio.countByTipoUsuario(Roles.ADMINISTRADOR) <= 1) {
            throw new ConflictoException("tipoUsuario", "Debe existir al menos un administrador.");
        }
        copiar(usuario, p, run, correo, p.tipoUsuario());
        if (p.password() != null && !p.password().isBlank()) {
            usuario.setClave(codificador.encode(p.password()));
        }
        return UsuarioRespuesta.desde(repositorio.save(usuario));
    }

    @Transactional
    public void eliminar(String run, String runSolicitante) {
        Usuario usuario = obtener(run);
        if (usuario.getRun().equals(runSolicitante)) {
            throw new ConflictoException(null, "No puedes eliminar el usuario con el que iniciaste sesion.");
        }
        if (Roles.ADMINISTRADOR.equals(usuario.getTipoUsuario())
                && repositorio.countByTipoUsuario(Roles.ADMINISTRADOR) <= 1) {
            throw new ConflictoException(null, "Debe existir al menos un administrador.");
        }
        repositorio.delete(usuario);
    }

    private String normalizarRun(String run) {
        return run == null ? "" : run.trim().toUpperCase();
    }

    private void validarRun(String run) {
        if (!ValidadorRun.esValido(run)) {
            throw new DatosInvalidosException("run", "El RUN ingresado no es valido.");
        }
    }

    private void validarTipo(String tipo) {
        if (!Roles.esValido(tipo)) {
            throw new DatosInvalidosException("tipoUsuario", "El tipo de usuario debe ser Administrador, Vendedor o Cliente.");
        }
    }

    private void copiar(Usuario usuario, UsuarioPeticion p, String run, String correo, String tipo) {
        usuario.setRun(run);
        usuario.setNombre(p.nombre().trim());
        usuario.setApellidos(p.apellidos().trim());
        usuario.setCorreo(correo);
        usuario.setFechaNacimiento(p.fechaNacimiento() == null || p.fechaNacimiento().isBlank() ? null : p.fechaNacimiento());
        usuario.setTipoUsuario(tipo);
        usuario.setRegion(p.region().trim());
        usuario.setComuna(p.comuna().trim());
        usuario.setDireccion(p.direccion().trim());
    }
}
