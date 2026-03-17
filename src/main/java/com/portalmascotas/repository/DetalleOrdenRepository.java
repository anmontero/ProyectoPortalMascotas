package com.portalmascotas.repository;

import com.portalmascotas.domain.DetalleOrden;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetalleOrdenRepository extends JpaRepository<DetalleOrden, Integer> {

    public List<DetalleOrden> findByOrdenCompraIdOrdenOrderByIdDetalleAsc(Integer idOrden);
}