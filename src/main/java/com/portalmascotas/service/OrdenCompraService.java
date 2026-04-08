package com.portalmascotas.service;

import com.portalmascotas.domain.CarritoItem;
import com.portalmascotas.domain.DetalleOrden;
import com.portalmascotas.domain.OrdenCompra;
import com.portalmascotas.domain.Producto;
import com.portalmascotas.domain.Usuario;
import com.portalmascotas.repository.DetalleOrdenRepository;
import com.portalmascotas.repository.OrdenCompraRepository;
import com.portalmascotas.repository.ProductoRepository;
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
    private final ProductoRepository productoRepository;

    public OrdenCompraService(OrdenCompraRepository ordenCompraRepository,
            DetalleOrdenRepository detalleOrdenRepository,
            ProductoRepository productoRepository) {
        this.ordenCompraRepository = ordenCompraRepository;
        this.detalleOrdenRepository = detalleOrdenRepository;
        this.productoRepository = productoRepository;
    }

    @Transactional(readOnly = true)
    public List<OrdenCompra> getOrdenes() {
        return ordenCompraRepository.findAllByOrderByFechaOrdenDesc();
    }

    @Transactional(readOnly = true)
    public List<OrdenCompra> getOrdenesPorUsuario(Integer idUsuario) {
        return ordenCompraRepository.findByUsuarioIdUsuarioOrderByFechaOrdenDesc(idUsuario);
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
    public OrdenCompra crearOrdenDesdeCarrito(Usuario usuario, List<CarritoItem> carrito) {
        if (carrito == null || carrito.isEmpty()) {
            throw new IllegalArgumentException("El carrito está vacío.");
        }

        for (CarritoItem item : carrito) {
            Producto producto = productoRepository.findById(item.getIdProducto())
                    .orElseThrow(() -> new IllegalArgumentException("El producto no existe."));

            if (!producto.isActivo()) {
                throw new IllegalArgumentException("El accesorio " + producto.getDescripcion() + " no está disponible.");
            }

            if (item.getCantidad() == null || item.getCantidad() < 1) {
                throw new IllegalArgumentException("La cantidad debe ser mayor o igual a 1.");
            }

            if (producto.getExistencias() == null || producto.getExistencias() < item.getCantidad()) {
                throw new IllegalArgumentException(
                        "No hay existencias suficientes para " + producto.getDescripcion()
                        + ". Disponibles: " + (producto.getExistencias() == null ? 0 : producto.getExistencias()) + "."
                );
            }
        }

        OrdenCompra orden = new OrdenCompra();
        orden.setUsuario(usuario);
        orden.setFechaOrden(LocalDateTime.now());
        orden.setEstado("Pendiente");
        orden.setObservacion("Orden generada desde carrito");
        orden.setTotal(BigDecimal.ZERO);

        orden = ordenCompraRepository.save(orden);

        BigDecimal total = BigDecimal.ZERO;

        for (CarritoItem item : carrito) {
            Producto producto = productoRepository.findById(item.getIdProducto())
                    .orElseThrow(() -> new IllegalArgumentException("El producto no existe."));

            DetalleOrden detalle = new DetalleOrden();
            detalle.setOrdenCompra(orden);
            detalle.setProducto(producto);
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setSubtotal(producto.getPrecio().multiply(BigDecimal.valueOf(item.getCantidad())));

            detalleOrdenRepository.save(detalle);
            total = total.add(detalle.getSubtotal());

            producto.setExistencias(producto.getExistencias() - item.getCantidad());
            productoRepository.save(producto);
        }

        orden.setTotal(total);
        ordenCompraRepository.save(orden);

        return orden;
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