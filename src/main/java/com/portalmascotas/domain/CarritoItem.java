package com.portalmascotas.domain;

import java.io.Serializable;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class CarritoItem implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer idProducto;
    private String descripcion;
    private BigDecimal precio;
    private Integer cantidad;
    private String rutaImagen;

    public BigDecimal getSubtotal() {
        if (precio == null || cantidad == null) {
            return BigDecimal.ZERO;
        }
        return precio.multiply(BigDecimal.valueOf(cantidad));
    }
}