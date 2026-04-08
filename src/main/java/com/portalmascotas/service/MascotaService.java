package com.portalmascotas.service;

import com.portalmascotas.domain.Mascota;
import com.portalmascotas.repository.MascotaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class MascotaService {

    private final MascotaRepository mascotaRepository;
    private final FirebaseStorageService firebaseStorageService;

    public MascotaService(MascotaRepository mascotaRepository, FirebaseStorageService firebaseStorageService) {
        this.mascotaRepository = mascotaRepository;
        this.firebaseStorageService = firebaseStorageService;
    }

    @Transactional(readOnly = true)
    public List<Mascota> getMascotas(boolean activo) {
        if (activo) {
            return mascotaRepository.findByActivoTrue();
        }
        return mascotaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Mascota> getMascota(Integer idMascota) {
        return mascotaRepository.findById(idMascota);
    }

    @Transactional
    public void save(Mascota mascota, MultipartFile imagenFile) {
        if (mascota.getEstado() == null || mascota.getEstado().isBlank()) {
            mascota.setEstado("Disponible");
        }

        mascota = mascotaRepository.save(mascota);

        if (imagenFile != null && !imagenFile.isEmpty()) {
            try {
                String rutaImagen = firebaseStorageService.uploadImage(
                        imagenFile, "mascota", mascota.getIdMascota());
                mascota.setRutaImagen(rutaImagen);
                mascotaRepository.save(mascota);
            } catch (Exception e) {
                // Si falla Firebase, la mascota igual queda guardada.
            }
        }
    }

    @Transactional
    public void delete(Integer idMascota) {
        if (!mascotaRepository.existsById(idMascota)) {
            throw new IllegalArgumentException("La mascota con ID " + idMascota + " no existe.");
        }
        try {
            mascotaRepository.deleteById(idMascota);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se puede eliminar la mascota. Tiene datos asociados.", e);
        }
    }
}