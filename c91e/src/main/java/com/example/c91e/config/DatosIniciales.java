package com.example.c91e.config;

import com.example.c91e.entity.Cupon;
import com.example.c91e.entity.Producto;
import com.example.c91e.repository.CuponRepository;
import com.example.c91e.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DatosIniciales implements CommandLineRunner {

    @Autowired
    private ProductoRepository productos;

    @Autowired
    private CuponRepository cupones;

    @Override
    public void run(String... args) {
        if (productos.count() == 0) {
            producto("SE001", "Envio estandar", "Entrega en 24 horas habiles dentro de la Region Metropolitana. Incluye seguimiento en linea del estado del envio y comprobante digital de entrega firmado por el destinatario.", 5000, 120, 20, "SERVICIO", "/assets/img/envio-standar.png");
            producto("SE002", "Envio expres", "Entrega garantizada en 4 horas. Ideal para farmacias y retail que necesitan reponer stock el mismo dia. Asignacion prioritaria de repartidor y vehiculo.", 10000, 60, 15, "SERVICIO", "/assets/img/envio-expres.png");
            producto("SE003", "Envio urgente", "Entrega en 1 hora con moto dedicada. El repartidor sale de inmediato hacia el punto de retiro y no realiza otras entregas en el trayecto.", 15000, 25, 10, "SERVICIO", "/assets/img/envio-urgente.png");
            producto("SE004", "Envio de gran volumen", "Para paquetes de gran tamano o pallets. Se asigna furgoneta o camioneta segun la capacidad en kilos declarada por el cliente.", 12000, 18, 5, "SERVICIO", "/assets/img/envio-volumen.png");
            producto("EMB010", "Caja de carton reforzada 40x30x30", "Caja de doble corrugado resistente hasta 20 kg. Recomendada para envios fragiles.", 1990, 340, 50, "EMBALAJE", "/assets/img/caja-carton.png");
            producto("EMB011", "Rollo film burbuja 10 metros", "Proteccion adicional para productos fragiles como vidrio, electronica o medicamentos.", 3490, 12, 15, "EMBALAJE", "/assets/img/film-burbuja.png");
            producto("SEG020", "Seguro de carga hasta 500.000", "Cobertura por perdida o dano del contenido del paquete hasta 500.000 pesos.", 4500, 200, 30, "SEGURO", "/assets/img/seguro.png");
            producto("PLN030", "Cotizacion plan empresas", "Evaluacion sin costo de un plan mensual a medida para empresas con mas de 50 envios al mes. Un ejecutivo se contacta en 24 horas.", 0, 999, 0, "PLAN", "/assets/img/plan-empresas.png");
            producto("EMB012", "Sobre porta documentos A4", "Sobre plastico resistente al agua para el envio de documentos, contratos y recetas.", 890, 0, 25, "EMBALAJE", "/assets/img/sobre.png");
            producto("SE005", "Retiro programado en domicilio", "El repartidor pasa a retirar el paquete en la direccion y horario que el cliente indique, sin costo adicional de traslado.", 2500, 80, 20, "SERVICIO", "/assets/img/retiro.png");
            producto("SEG021", "Seguro premium hasta 2.000.000", "Cobertura ampliada para mercaderia de alto valor. Requiere declaracion previa del contenido.", 12900, 45, 10, "SEGURO", "/assets/img/seguro-premium.png");
            producto("PLN031", "Plan farmacias 100 envios", "Bolsa de 100 envios expres mensuales con tarifa preferente para cadenas de farmacias.", 780000, 10, 3, "PLAN", "/assets/img/plan-farmacias.png");
        }
        if (cupones.count() == 0) {
            cupon("EXPRESS10", 0.10, "10% de descuento en tu compra");
            cupon("FLOTA20", 0.20, "20% de descuento para clientes de flota");
            cupon("DUOC15", 0.15, "15% de descuento para la comunidad DuocUC");
        }
    }

    private void producto(String codigo, String nombre, String descripcion, int precio, int stock,
            int stockCritico, String categoria, String imagen) {
        Producto p = new Producto();
        p.setCodigo(codigo);
        p.setNombre(nombre);
        p.setDescripcion(descripcion);
        p.setPrecio(precio);
        p.setStock(stock);
        p.setStockCritico(stockCritico);
        p.setCategoria(categoria);
        p.setImagen(imagen);
        productos.save(p);
    }

    private void cupon(String codigo, double descuento, String descripcion) {
        Cupon c = new Cupon();
        c.setCodigo(codigo);
        c.setDescuento(descuento);
        c.setDescripcion(descripcion);
        cupones.save(c);
    }
}
