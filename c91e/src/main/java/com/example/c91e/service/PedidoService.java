package com.example.c91e.service;

import com.example.c91e.dto.ItemPeticion;
import com.example.c91e.dto.PedidoPeticion;
import com.example.c91e.dto.PedidoRespuesta;
import com.example.c91e.entity.Cupon;
import com.example.c91e.entity.LineaPedido;
import com.example.c91e.entity.Pedido;
import com.example.c91e.entity.Producto;
import com.example.c91e.exception.ConflictoException;
import com.example.c91e.exception.DatosInvalidosException;
import com.example.c91e.exception.RecursoNoEncontradoException;
import com.example.c91e.repository.CuponRepository;
import com.example.c91e.repository.PedidoRepository;
import com.example.c91e.repository.ProductoRepository;
import com.example.c91e.util.Estados;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PedidoService {

    @Autowired
    private PedidoRepository pedidos;

    @Autowired
    private ProductoRepository productos;

    @Autowired
    private CuponRepository cupones;

    @Transactional
    public PedidoRespuesta crear(PedidoPeticion p, String run, String nombre) {
        Pedido pedido = new Pedido();
        pedido.setRunCliente(run);
        pedido.setNombreCliente(nombre == null ? run : nombre);
        pedido.setDireccion(p.direccion().trim());
        pedido.setFecha(LocalDateTime.now().withNano(0));
        pedido.setEstado(Estados.SOLICITADO);
        int subtotal = 0;
        for (ItemPeticion item : p.items()) {
            Producto producto = productos.findByCodigo(item.codigoProducto().trim().toUpperCase())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "No existe el producto " + item.codigoProducto()));
            if (producto.getStock() < item.cantidad()) {
                throw new ConflictoException("items", "No hay stock suficiente de " + producto.getNombre() + ".");
            }
            producto.setStock(producto.getStock() - item.cantidad());
            productos.save(producto);
            LineaPedido linea = new LineaPedido();
            linea.setPedido(pedido);
            linea.setCodigoProducto(producto.getCodigo());
            linea.setNombreProducto(producto.getNombre());
            linea.setPrecioUnitario(producto.getPrecio());
            linea.setCantidad(item.cantidad());
            pedido.getLineas().add(linea);
            subtotal += producto.getPrecio() * item.cantidad();
        }
        int descuento = 0;
        if (p.cupon() != null && !p.cupon().isBlank()) {
            Cupon cupon = cupones.findByCodigoIgnoreCase(p.cupon().trim())
                    .orElseThrow(() -> new DatosInvalidosException("cupon", "El cupon ingresado no existe."));
            pedido.setCupon(cupon.getCodigo());
            descuento = (int) Math.round(subtotal * cupon.getDescuento());
        }
        pedido.setSubtotal(subtotal);
        pedido.setDescuento(descuento);
        pedido.setTotal(subtotal - descuento);
        return PedidoRespuesta.desde(pedidos.save(pedido));
    }

    @Transactional(readOnly = true)
    public List<PedidoRespuesta> listarTodos() {
        return pedidos.findAllByOrderByFechaDesc().stream().map(PedidoRespuesta::desde).toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoRespuesta> listarDe(String run) {
        return pedidos.findByRunClienteOrderByFechaDesc(run).stream().map(PedidoRespuesta::desde).toList();
    }

    @Transactional(readOnly = true)
    public PedidoRespuesta buscar(Long id, String run, boolean personal) {
        Pedido pedido = obtener(id);
        if (personal && !pedido.getRunCliente().equals(run)) {
            throw new RecursoNoEncontradoException("No existe el pedido " + id);
        }
        return PedidoRespuesta.desde(pedido);
    }

    @Transactional
    public PedidoRespuesta cambiarEstado(Long id, String estado) {
        if (!Estados.TODOS.contains(estado)) {
            throw new DatosInvalidosException("estado", "El estado no es valido.");
        }
        Pedido pedido = obtener(id);
        if (Estados.CANCELADO.equals(pedido.getEstado()) || Estados.ENTREGADO.equals(pedido.getEstado())) {
            throw new ConflictoException("estado", "El pedido ya esta cerrado y no puede cambiar de estado.");
        }
        if (Estados.CANCELADO.equals(estado)) {
            devolverStock(pedido);
        }
        pedido.setEstado(estado);
        return PedidoRespuesta.desde(pedidos.save(pedido));
    }

    @Transactional
    public PedidoRespuesta cancelarPropio(Long id, String run) {
        Pedido pedido = obtener(id);
        if (!pedido.getRunCliente().equals(run)) {
            throw new RecursoNoEncontradoException("No existe el pedido " + id);
        }
        if (!Estados.SOLICITADO.equals(pedido.getEstado())) {
            throw new ConflictoException("estado", "Solo se pueden cancelar pedidos en estado Solicitado.");
        }
        devolverStock(pedido);
        pedido.setEstado(Estados.CANCELADO);
        return PedidoRespuesta.desde(pedidos.save(pedido));
    }

    private void devolverStock(Pedido pedido) {
        for (LineaPedido linea : pedido.getLineas()) {
            productos.findByCodigo(linea.getCodigoProducto()).ifPresent(prod -> {
                prod.setStock(prod.getStock() + linea.getCantidad());
                productos.save(prod);
            });
        }
    }

    private Pedido obtener(Long id) {
        return pedidos.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el pedido " + id));
    }
}
