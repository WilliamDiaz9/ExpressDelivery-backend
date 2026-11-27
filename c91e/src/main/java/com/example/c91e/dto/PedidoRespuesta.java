package com.example.c91e.dto;

import com.example.c91e.entity.Pedido;
import java.util.List;

public record PedidoRespuesta(
        Long id,
        String runCliente,
        String nombreCliente,
        String direccion,
        String fecha,
        String estado,
        String cupon,
        int subtotal,
        int descuento,
        int total,
        List<Linea> lineas) {

    public record Linea(String codigoProducto, String nombreProducto, int precioUnitario, int cantidad) {
    }

    public static PedidoRespuesta desde(Pedido p) {
        List<Linea> lineas = p.getLineas().stream()
                .map(l -> new Linea(l.getCodigoProducto(), l.getNombreProducto(), l.getPrecioUnitario(), l.getCantidad()))
                .toList();
        return new PedidoRespuesta(p.getId(), p.getRunCliente(), p.getNombreCliente(), p.getDireccion(),
                p.getFecha().toString(), p.getEstado(), p.getCupon(), p.getSubtotal(), p.getDescuento(),
                p.getTotal(), lineas);
    }
}
