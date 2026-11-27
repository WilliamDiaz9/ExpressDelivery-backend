package com.example.c91e.repository;

import com.example.c91e.entity.Pedido;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByRunClienteOrderByFechaDesc(String runCliente);

    List<Pedido> findAllByOrderByFechaDesc();
}
