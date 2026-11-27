package com.example.a7f3.config;

import com.example.a7f3.entity.Usuario;
import com.example.a7f3.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DatosIniciales implements CommandLineRunner {

    @Autowired
    private UsuarioRepository repositorio;

    @Autowired
    private PasswordEncoder codificador;

    @Override
    public void run(String... args) {
        if (repositorio.count() > 0) {
            return;
        }
        crear("190110222", "Axel", "Contreras Rojas", "axel.contreras@duoc.cl", "2001-03-14", "Administrador",
                "Region Metropolitana de Santiago", "Santiago", "Av. Libertador Bernardo O'Higgins 1234, oficina 501", "admin1");
        crear("175558888", "Alexis", "Encalada Munoz", "alexis.encalada@duoc.cl", "1999-08-02", "Vendedor",
                "Region Metropolitana de Santiago", "Maipu", "Calle Pajaritos 456", "vende1");
        crear("201234565", "Isidora", "Carreno Silva", "isidora.carreno@duoc.cl", "2002-11-27", "Cliente",
                "Region de Valparaiso", "Vina del Mar", "Av. San Martin 890, depto 21", "clien1");
        crear("162345672", "Marcela", "Fuentes Vera", "marcela.fuentes@gmail.com", "1996-05-19", "Cliente",
                "Region del Biobio", "Concepcion", "Barros Arana 220", "farma1");
        crear("134567899", "Rodrigo", "Pizarro Leon", "rodrigo.pizarro@profesor.duoc.cl", "1988-01-09", "Vendedor",
                "Region Metropolitana de Santiago", "Providencia", "Av. Providencia 2020, piso 3", "vende2");
    }

    private void crear(String run, String nombre, String apellidos, String correo, String fechaNacimiento,
            String tipoUsuario, String region, String comuna, String direccion, String password) {
        Usuario usuario = new Usuario();
        usuario.setRun(run);
        usuario.setNombre(nombre);
        usuario.setApellidos(apellidos);
        usuario.setCorreo(correo);
        usuario.setFechaNacimiento(fechaNacimiento);
        usuario.setTipoUsuario(tipoUsuario);
        usuario.setRegion(region);
        usuario.setComuna(comuna);
        usuario.setDireccion(direccion);
        usuario.setClave(codificador.encode(password));
        repositorio.save(usuario);
    }
}
