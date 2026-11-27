package com.example.c91e.service;

import com.example.c91e.dto.ProductoPeticion;
import com.example.c91e.entity.Producto;
import com.example.c91e.exception.ConflictoException;
import com.example.c91e.exception.RecursoNoEncontradoException;
import com.example.c91e.repository.ProductoRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductoService {

    @Autowired
    private ProductoRepository repositorio;

    public List<Producto> listar() {
        return repositorio.findAll();
    }

    public Producto buscar(String codigo) {
        return repositorio.findByCodigo(codigo.trim().toUpperCase())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un producto con codigo " + codigo));
    }

    @Transactional
    public Producto crear(ProductoPeticion p) {
        String codigo = p.codigo().trim().toUpperCase();
        if (repositorio.existsByCodigo(codigo)) {
            throw new ConflictoException("codigo", "Ya existe un producto con este codigo.");
        }
        Producto producto = new Producto();
        copiar(producto, p, codigo);
        return repositorio.save(producto);
    }

    @Transactional
    public Producto actualizar(String codigoOriginal, ProductoPeticion p) {
        Producto producto = buscar(codigoOriginal);
        String codigo = p.codigo().trim().toUpperCase();
        if (!codigo.equals(producto.getCodigo()) && repositorio.existsByCodigo(codigo)) {
            throw new ConflictoException("codigo", "Ya existe un producto con este codigo.");
        }
        copiar(producto, p, codigo);
        return repositorio.save(producto);
    }

    @Transactional
    public void eliminar(String codigo) {
        repositorio.delete(buscar(codigo));
    }

    private void copiar(Producto producto, ProductoPeticion p, String codigo) {
        producto.setCodigo(codigo);
        producto.setNombre(p.nombre().trim());
        producto.setDescripcion(p.descripcion() == null ? "" : p.descripcion().trim());
        producto.setPrecio(p.precio());
        producto.setStock(p.stock());
        producto.setStockCritico(p.stockCritico());
        producto.setCategoria(p.categoria().trim().toUpperCase());
        producto.setImagen(p.imagen() == null ? "" : p.imagen().trim());
    }
}
