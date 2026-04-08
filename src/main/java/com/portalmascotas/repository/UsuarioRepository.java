package com.portalmascotas.repository;

import com.portalmascotas.domain.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    public List<Usuario> findByActivoTrue();

    public Optional<Usuario> findByUsername(String username);

    public Optional<Usuario> findByCorreo(String correo);

    public boolean existsByUsername(String username);

    public boolean existsByCorreo(String correo);
}