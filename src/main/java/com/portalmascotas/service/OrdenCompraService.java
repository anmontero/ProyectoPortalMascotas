package com.portalmascotas.service;

import com.portalmascotas.domain.DetalleOrden;
import com.portalmascotas.domain.OrdenCompra;
import com.portalmascotas.repository.DetalleOrdenRepository;
import com.portalmascotas.repository.OrdenCompraRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrdenCompraService {

    private final OrdenCompraRepository ordenCompraRepository;
    private final DetalleOrdenRepository detalleOrdenRepository;

    public OrdenCompraService(OrdenCompraRepository ordenCompraRepository, DetalleOrdenRepository detalleOrdenRepository) {
        this.ordenCompraRepository = ordenCompraRepository;
        this.detalleOrdenRepository = detalleOrdenRepository;
    }

    @Transactional(readOnly = true)
    public List<OrdenCompra> getOrdenes() {
        return ordenCompraRepository.findAllByOrderByFechaOrdenDesc();
    }

    @Transactional(readOnly = true)
    public Optional<OrdenCompra> getOrden(Integer idOrden) {
        return ordenCompraRepository.findById(idOrden);
    }

    @Transactional
    public void save(OrdenCompra ordenCompra) {
        if (ordenCompra.getFechaOrden() == null) {
            ordenCompra.setFechaOrden(LocalDateTime.now());
        }
        if (ordenCompra.getTotal() == null) {
            ordenCompra.setTotal(BigDecimal.ZERO);
        }
        ordenCompraRepository.save(ordenCompra);
    }

    @Transactional
    public void delete(Integer idOrden) {
        if (!ordenCompraRepository.existsById(idOrden)) {
            throw new IllegalArgumentException("La orden con ID " + idOrden + " no existe.");
        }
        try {
            ordenCompraRepository.deleteById(idOrden);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se puede eliminar la orden. Tiene datos asociados.", e);
        }
    }

    @Transactional
    public void recalcularTotal(Integer idOrden) {
        OrdenCompra orden = ordenCompraRepository.findById(idOrden)
                .orElseThrow(() -> new IllegalArgumentException("La orden no existe."));

        List<DetalleOrden> detalles = detalleOrdenRepository.findByOrdenCompraIdOrdenOrderByIdDetalleAsc(idOrden);
        BigDecimal total = BigDecimal.ZERO;

        for (DetalleOrden detalle : detalles) {
            if (detalle.getSubtotal() != null) {
                total = total.add(detalle.getSubtotal());
            }
        }

        orden.setTotal(total);
        ordenCompraRepository.save(orden);
    }
}