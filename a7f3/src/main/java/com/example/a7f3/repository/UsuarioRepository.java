package com.example.a7f3.repository;

import com.example.a7f3.entity.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByRun(String run);

    Optional<Usuario> findByCorreoIgnoreCase(String correo);

    boolean existsByRun(String run);

    boolean existsByCorreoIgnoreCase(String correo);

    long countByTipoUsuario(String tipoUsuario);
}
