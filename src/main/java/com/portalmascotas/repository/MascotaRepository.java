package com.portalmascotas.repository;

import com.portalmascotas.domain.Mascota;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MascotaRepository extends JpaRepository<Mascota, Integer> {

    public List<Mascota> findByActivoTrue();
}