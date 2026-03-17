package com.portalmascotas.repository;

import com.portalmascotas.domain.Categoria;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {

    public List<Categoria> findByActivoTrue();

    
    public List<Categoria> findDistinctByActivoTrueAndDescripcionContainingIgnoreCaseAndProductosActivoTrue(
            String textoDescripcion);

    
    @Query("SELECT c "
            + "FROM Categoria c "
            + "JOIN c.productos p "
            + "WHERE c.activo = true "
            + "AND LOWER(c.descripcion) LIKE LOWER(CONCAT('%', :textoDescripcion, '%')) "
            + "AND p.activo = true "
            + "GROUP BY c "
            + "HAVING COUNT(p) >= :cantidadMinProductos "
            + "ORDER BY COUNT(p) DESC")
    public List<Categoria> consultaJPQLCategorias(@Param("cantidadMinProductos") Long cantidadMinProductos,
            @Param("textoDescripcion") String textoDescripcion);

    
    @Query(nativeQuery = true,
            value = "SELECT c.* "
            + "FROM categoria c "
            + "INNER JOIN producto p ON c.id_categoria = p.id_categoria "
            + "WHERE c.activo = true "
            + "AND LOWER(c.descripcion) LIKE LOWER(CONCAT('%', :textoDescripcion, '%')) "
            + "AND p.activo = true "
            + "GROUP BY c.id_categoria, c.descripcion, c.ruta_imagen, c.activo "
            + "HAVING COUNT(p.id_producto) >= :cantidadMinProductos "
            + "ORDER BY COUNT(p.id_producto) DESC")
    public List<Categoria> consultaSQLCategorias(@Param("cantidadMinProductos") Long cantidadMinProductos,
            @Param("textoDescripcion") String textoDescripcion);
}