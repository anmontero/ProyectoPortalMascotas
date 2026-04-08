package com.portalmascotas.service;

import com.portalmascotas.domain.RegistroUsuario;
import com.portalmascotas.domain.Rol;
import com.portalmascotas.domain.Usuario;
import com.portalmascotas.repository.RolRepository;
import com.portalmascotas.repository.UsuarioRepository;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final FirebaseStorageService firebaseStorageService;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            FirebaseStorageService firebaseStorageService,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.firebaseStorageService = firebaseStorageService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<Usuario> getUsuarios(boolean activo) {
        if (activo) {
            return usuarioRepository.findByActivoTrue();
        }
        return usuarioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuario(Integer idUsuario) {
        return usuarioRepository.findById(idUsuario);
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuarioPorUsername(String username) {
        return usuarioRepository.findByUsername(username);
    }

    @Transactional
    public void save(Usuario usuario, Integer[] rolesSeleccionados, MultipartFile imagenFile) {
        validarDuplicados(usuario);

        List<Rol> roles = new ArrayList<>();

        if (rolesSeleccionados != null) {
            for (Integer idRol : rolesSeleccionados) {
                rolRepository.findById(idRol).ifPresent(roles::add);
            }
        }

        if (usuario.getIdUsuario() != null) {
            Usuario usuarioActual = usuarioRepository.findById(usuario.getIdUsuario())
                    .orElseThrow(() -> new IllegalStateException("El usuario no existe."));

            if (usuario.getRutaImagen() == null || usuario.getRutaImagen().isBlank()) {
                usuario.setRutaImagen(usuarioActual.getRutaImagen());
            }

            if (usuario.getPassword() == null || usuario.getPassword().isBlank()) {
                usuario.setPassword(usuarioActual.getPassword());
            } else if (!(usuario.getPassword().startsWith("$2a$")
                    || usuario.getPassword().startsWith("$2b$")
                    || usuario.getPassword().startsWith("$2y$"))) {
                usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
            }
        } else {
            if (usuario.getPassword() == null || usuario.getPassword().isBlank()) {
                throw new IllegalStateException("La contraseña es obligatoria.");
            }
            usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        }

        usuario.setRoles(roles);
        usuario = usuarioRepository.save(usuario);

        if (imagenFile != null && !imagenFile.isEmpty()) {
            try {
                String rutaImagen = firebaseStorageService.uploadImage(
                        imagenFile, "usuario",
                        usuario.getIdUsuario());
                usuario.setRutaImagen(rutaImagen);
                usuarioRepository.save(usuario);
            } catch (IOException e) {
            }
        }
    }

    private void validarDuplicados(Usuario usuario) {
        Optional<Usuario> usuarioPorUsername = usuarioRepository.findByUsername(usuario.getUsername());
        if (usuarioPorUsername.isPresent()) {
            boolean esOtroUsuario = usuario.getIdUsuario() == null
                    || !usuarioPorUsername.get().getIdUsuario().equals(usuario.getIdUsuario());

            if (esOtroUsuario) {
                throw new IllegalStateException("Ya existe un usuario con ese nombre de usuario.");
            }
        }

        Optional<Usuario> usuarioPorCorreo = usuarioRepository.findByCorreo(usuario.getCorreo());
        if (usuarioPorCorreo.isPresent()) {
            boolean esOtroUsuario = usuario.getIdUsuario() == null
                    || !usuarioPorCorreo.get().getIdUsuario().equals(usuario.getIdUsuario());

            if (esOtroUsuario) {
                throw new IllegalStateException("Ya existe un usuario con ese correo.");
            }
        }
    }

    @Transactional
    public void registrarUsuario(RegistroUsuario registroUsuario) {
        if (usuarioRepository.existsByUsername(registroUsuario.getUsername())) {
            throw new IllegalStateException("Ya existe un usuario con ese nombre de usuario.");
        }

        if (usuarioRepository.existsByCorreo(registroUsuario.getCorreo())) {
            throw new IllegalStateException("Ya existe un usuario con ese correo.");
        }

        Rol rolUsuario = rolRepository.findByNombre("USER").orElseGet(() -> {
            Rol nuevoRol = new Rol();
            nuevoRol.setNombre("USER");
            nuevoRol.setDescripcion("Rol de usuario del sistema");
            return rolRepository.save(nuevoRol);
        });

        Usuario usuario = new Usuario();
        usuario.setNombre(registroUsuario.getNombre());
        usuario.setApellidos(registroUsuario.getApellidos());
        usuario.setUsername(registroUsuario.getUsername());
        usuario.setCorreo(registroUsuario.getCorreo());
        usuario.setTelefono(registroUsuario.getTelefono());
        usuario.setPassword(passwordEncoder.encode(registroUsuario.getPassword()));
        usuario.setActivo(true);

        List<Rol> roles = new ArrayList<>();
        roles.add(rolUsuario);
        usuario.setRoles(roles);

        usuarioRepository.save(usuario);
    }

    @Transactional
    public void delete(Integer idUsuario) {
        if (!usuarioRepository.existsById(idUsuario)) {
            throw new IllegalArgumentException("El usuario con ID " + idUsuario + " no existe.");
        }
        try {
            usuarioRepository.deleteById(idUsuario);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se puede eliminar el usuario. Tiene datos asociados.", e);
        }
    }
}