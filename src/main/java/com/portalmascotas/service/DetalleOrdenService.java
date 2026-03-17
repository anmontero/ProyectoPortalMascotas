package com.portalmascotas.service;

import com.portalmascotas.domain.DetalleOrden;
import com.portalmascotas.domain.OrdenCompra;
import com.portalmascotas.domain.Producto;
import com.portalmascotas.repository.DetalleOrdenRepository;
import com.portalmascotas.repository.OrdenCompraRepository;
import com.portalmascotas.repository.ProductoRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DetalleOrdenService {

    private final DetalleOrdenRepository detalleOrdenRepository;
    private final OrdenCompraRepository ordenCompraRepository;
    private final ProductoRepository productoRepository;
    private final OrdenCompraService ordenCompraService;

    public DetalleOrdenService(DetalleOrdenRepository detalleOrdenRepository,
            OrdenCompraRepository ordenCompraRepository,
            ProductoRepository productoRepository,
            OrdenCompraService ordenCompraService) {
        this.detalleOrdenRepository = detalleOrdenRepository;
        this.ordenCompraRepository = ordenCompraRepository;
        this.productoRepository = productoRepository;
        this.ordenCompraService = ordenCompraService;
    }

    @Transactional(readOnly = true)
    public List<DetalleOrden> getDetallesPorOrden(Integer idOrden) {
        return detalleOrdenRepository.findByOrdenCompraIdOrdenOrderByIdDetalleAsc(idOrden);
    }

    @Transactional(readOnly = true)
    public Optional<DetalleOrden> getDetalle(Integer idDetalle) {
        return detalleOrdenRepository.findById(idDetalle);
    }

    @Transactional
    public void save(DetalleOrden detalleOrden) {
        Integer idOrden = detalleOrden.getOrdenCompra().getIdOrden();
        Integer idProducto = detalleOrden.getProducto().getIdProducto();

        OrdenCompra orden = ordenCompraRepository.findById(idOrden)
                .orElseThrow(() -> new IllegalArgumentException("La orden no existe."));
        Producto producto = productoRepository.findById(idProducto)
                .orElseThrow(() -> new IllegalArgumentException("El producto no existe."));

        detalleOrden.setOrdenCompra(orden);
        detalleOrden.setProducto(producto);

        BigDecimal precioUnitario = producto.getPrecio();
        BigDecimal subtotal = precioUnitario.multiply(BigDecimal.valueOf(detalleOrden.getCantidad()));

        detalleOrden.setPrecioUnitario(precioUnitario);
        detalleOrden.setSubtotal(subtotal);

        detalleOrdenRepository.save(detalleOrden);
        ordenCompraService.recalcularTotal(idOrden);
    }

    @Transactional
    public void delete(Integer idDetalle) {
        DetalleOrden detalle = detalleOrdenRepository.findById(idDetalle)
                .orElseThrow(() -> new IllegalArgumentException("El detalle no existe."));

        Integer idOrden = detalle.getOrdenCompra().getIdOrden();

        try {
            detalleOrdenRepository.deleteById(idDetalle);
            ordenCompraService.recalcularTotal(idOrden);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se puede eliminar el detalle. Tiene datos asociados.", e);
        }
    }
}