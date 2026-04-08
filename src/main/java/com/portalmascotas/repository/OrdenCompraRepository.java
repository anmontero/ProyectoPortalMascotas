package com.portalmascotas.repository;

import com.portalmascotas.domain.OrdenCompra;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrdenCompraRepository extends JpaRepository<OrdenCompra, Integer> {

    public List<OrdenCompra> findAllByOrderByFechaOrdenDesc();

    public List<OrdenCompra> findByUsuarioIdUsuarioOrderByFechaOrdenDesc(Integer idUsuario);
}