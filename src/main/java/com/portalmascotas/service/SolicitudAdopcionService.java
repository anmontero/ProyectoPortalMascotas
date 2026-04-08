package com.portalmascotas.service;

import com.portalmascotas.domain.SolicitudAdopcion;
import com.portalmascotas.repository.SolicitudAdopcionRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SolicitudAdopcionService {

    private final SolicitudAdopcionRepository solicitudAdopcionRepository;

    public SolicitudAdopcionService(SolicitudAdopcionRepository solicitudAdopcionRepository) {
        this.solicitudAdopcionRepository = solicitudAdopcionRepository;
    }

    @Transactional(readOnly = true)
    public List<SolicitudAdopcion> getSolicitudes() {
        return solicitudAdopcionRepository.findAllByOrderByFechaSolicitudDesc();
    }

    @Transactional(readOnly = true)
    public List<SolicitudAdopcion> getSolicitudesPorUsuario(Integer idUsuario) {
        return solicitudAdopcionRepository.findByUsuarioIdUsuarioOrderByFechaSolicitudDesc(idUsuario);
    }

    @Transactional(readOnly = true)
    public Optional<SolicitudAdopcion> getSolicitud(Integer idSolicitud) {
        return solicitudAdopcionRepository.findById(idSolicitud);
    }

    @Transactional
    public void save(SolicitudAdopcion solicitud) {
        if (solicitud.getFechaSolicitud() == null) {
            solicitud.setFechaSolicitud(LocalDateTime.now());
        }
        if (solicitud.getEstado() == null || solicitud.getEstado().isBlank()) {
            solicitud.setEstado("Pendiente");
        }
        solicitudAdopcionRepository.save(solicitud);
    }

    @Transactional
    public void delete(Integer idSolicitud) {
        if (!solicitudAdopcionRepository.existsById(idSolicitud)) {
            throw new IllegalArgumentException("La solicitud con ID " + idSolicitud + " no existe.");
        }
        try {
            solicitudAdopcionRepository.deleteById(idSolicitud);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se puede eliminar la solicitud. Tiene datos asociados.", e);
        }
    }

    @Transactional
    public void aprobar(Integer idSolicitud) {
        SolicitudAdopcion solicitud = solicitudAdopcionRepository.findById(idSolicitud)
                .orElseThrow(() -> new IllegalArgumentException("La solicitud no existe."));
        solicitud.setEstado("Aprobada");
        solicitudAdopcionRepository.save(solicitud);
    }

    @Transactional
    public void rechazar(Integer idSolicitud) {
        SolicitudAdopcion solicitud = solicitudAdopcionRepository.findById(idSolicitud)
                .orElseThrow(() -> new IllegalArgumentException("La solicitud no existe."));
        solicitud.setEstado("Rechazada");
        solicitudAdopcionRepository.save(solicitud);
    }
}