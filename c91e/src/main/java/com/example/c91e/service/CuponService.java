package com.example.c91e.service;

import com.example.c91e.dto.CuponPeticion;
import com.example.c91e.entity.Cupon;
import com.example.c91e.exception.ConflictoException;
import com.example.c91e.exception.RecursoNoEncontradoException;
import com.example.c91e.repository.CuponRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CuponService {

    @Autowired
    private CuponRepository repositorio;

    public List<Cupon> listar() {
        return repositorio.findAll();
    }

    public Cupon buscar(String codigo) {
        return repositorio.findByCodigoIgnoreCase(codigo.trim())
                .orElseThrow(() -> new RecursoNoEncontradoException("El cupon " + codigo + " no existe."));
    }

    @Transactional
    public Cupon crear(CuponPeticion p) {
        String codigo = p.codigo().trim().toUpperCase();
        if (repositorio.existsByCodigoIgnoreCase(codigo)) {
            throw new ConflictoException("codigo", "Ya existe un cupon con este codigo.");
        }
        Cupon cupon = new Cupon();
        cupon.setCodigo(codigo);
        cupon.setDescuento(p.descuento());
        cupon.setDescripcion(p.descripcion() == null ? "" : p.descripcion().trim());
        return repositorio.save(cupon);
    }

    @Transactional
    public void eliminar(String codigo) {
        repositorio.delete(buscar(codigo));
    }
}
