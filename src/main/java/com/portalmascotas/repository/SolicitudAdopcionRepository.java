package com.portalmascotas.repository;

import com.portalmascotas.domain.SolicitudAdopcion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SolicitudAdopcionRepository extends JpaRepository<SolicitudAdopcion, Integer> {

    public List<SolicitudAdopcion> findAllByOrderByFechaSolicitudDesc();

    public List<SolicitudAdopcion> findByUsuarioIdUsuarioOrderByFechaSolicitudDesc(Integer idUsuario);
}