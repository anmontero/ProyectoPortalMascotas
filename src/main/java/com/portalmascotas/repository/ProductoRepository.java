package com.portalmascotas.repository;

import com.portalmascotas.domain.Producto;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    public List<Producto> findByActivoTrue();

    
    public List<Producto> findByPrecioBetweenOrderByDescripcion(double precioInf, double precioSup);

    @Query("SELECT a FROM Producto a where a.precio between :precioInf and :precioSup order by a.descripcion")
    public List<Producto> consultaJPQL(@Param("precioInf") double precioInf, @Param("precioSup") double precioSup);

    @Query(nativeQuery = true,
            value = "SELECT * FROM producto where precio between :precioInf and :precioSup order by descripcion")
    public List<Producto> consultaSQL(@Param("precioInf") double precioInf, @Param("precioSup") double precioSup);

    
    public List<Producto> findByActivoTrueAndPrecioBetweenAndExistenciasGreaterThanAndCategoriaActivoTrueAndCategoriaDescripcionContainingIgnoreCaseOrderByPrecioAsc(
            BigDecimal precioMin,
            BigDecimal precioMax,
            Integer existenciasMin,
            String descripcionCategoria);

    @Query("SELECT p "
            + "FROM Producto p "
            + "JOIN p.categoria c "
            + "WHERE p.activo = true "
            + "AND p.precio BETWEEN :precioMin AND :precioMax "
            + "AND p.existencias > :existenciasMin "
            + "AND c.activo = true "
            + "AND LOWER(c.descripcion) LIKE LOWER(CONCAT('%', :descripcionCategoria, '%')) "
            + "ORDER BY p.precio ASC")
    public List<Producto> consultaJPQLAvanzada(@Param("precioMin") BigDecimal precioMin,
            @Param("precioMax") BigDecimal precioMax,
            @Param("existenciasMin") Integer existenciasMin,
            @Param("descripcionCategoria") String descripcionCategoria);

    @Query(nativeQuery = true,
            value = "SELECT p.* "
            + "FROM producto p "
            + "INNER JOIN categoria c ON p.id_categoria = c.id_categoria "
            + "WHERE p.activo = true "
            + "AND p.precio BETWEEN :precioMin AND :precioMax "
            + "AND p.existencias > :existenciasMin "
            + "AND c.activo = true "
            + "AND LOWER(c.descripcion) LIKE LOWER(CONCAT('%', :descripcionCategoria, '%')) "
            + "ORDER BY p.precio ASC")
    public List<Producto> consultaSQLAvanzada(@Param("precioMin") BigDecimal precioMin,
            @Param("precioMax") BigDecimal precioMax,
            @Param("existenciasMin") Integer existenciasMin,
            @Param("descripcionCategoria") String descripcionCategoria);
}