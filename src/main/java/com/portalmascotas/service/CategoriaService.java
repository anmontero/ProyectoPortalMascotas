package com.portalmascotas.service;

import com.portalmascotas.repository.CategoriaRepository;
import com.portalmascotas.domain.Categoria;
import com.portalmascotas.domain.Producto;
import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CategoriaService {
    
    private final CategoriaRepository categoriaRepository;
    private final FirebaseStorageService firebaseStorageService;

    public CategoriaService(CategoriaRepository categoriaRepository, FirebaseStorageService firebaseStorageService) {
        this.categoriaRepository = categoriaRepository;
        this.firebaseStorageService = firebaseStorageService;
    }
    
    @Transactional(readOnly = true)
    public List<Categoria> getCategorias(boolean activo) {
        if (activo) {
            return categoriaRepository.findByActivoTrue();
        }
        return categoriaRepository.findAll();
    }
    
    @Transactional(readOnly = true)
    public Optional<Categoria> getCategoria(Integer idCategoria) {
        return categoriaRepository.findById(idCategoria);
    }
    
    @Transactional
    public void save(Categoria categoria, MultipartFile imagenFile) {
        categoria = categoriaRepository.save(categoria);
        if (imagenFile.isEmpty()) {
            return;
        }
        try {
            String rutaImagen = firebaseStorageService.uploadImage(imagenFile,
                    "categoria",
                    categoria.getIdCategoria());
            categoria.setRutaImagen(rutaImagen);
            categoriaRepository.save(categoria);
        } catch (IOException e) {
        }
    }
    
    @Transactional
    public void delete(Integer idCategoria) {
        if (!categoriaRepository.existsById(idCategoria)) {
            throw new IllegalArgumentException("La categoria con ID " + idCategoria + " no existe");
        }
        try {
            categoriaRepository.deleteById(idCategoria);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se puede eliminar la categoria, tiene datos asociados", e);
        }
    }

    
    @Transactional(readOnly = true)
    public List<Categoria> consultaDerivadaCategorias(Long cantidadMinProductos, String textoDescripcion) {
        List<Categoria> lista = categoriaRepository
                .findDistinctByActivoTrueAndDescripcionContainingIgnoreCaseAndProductosActivoTrue(textoDescripcion);

        return lista.stream()
                .filter(c -> contarProductosActivos(c) >= cantidadMinProductos)
                .sorted(Comparator.comparingLong(this::contarProductosActivos).reversed())
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Categoria> consultaJPQLCategorias(Long cantidadMinProductos, String textoDescripcion) {
        return categoriaRepository.consultaJPQLCategorias(cantidadMinProductos, textoDescripcion);
    }

    @Transactional(readOnly = true)
    public List<Categoria> consultaSQLCategorias(Long cantidadMinProductos, String textoDescripcion) {
        return categoriaRepository.consultaSQLCategorias(cantidadMinProductos, textoDescripcion);
    }

    private long contarProductosActivos(Categoria categoria) {
        if (categoria.getProductos() == null) {
            return 0;
        }

        return categoria.getProductos().stream()
                .filter(Producto::isActivo)
                .count();
    }
}