package com.portalmascotas.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import lombok.Data;

@Data
@Entity
@Table(name = "mascota")
public class Mascota implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_mascota")
    private Integer idMascota;

    @Column(nullable = false, length = 50)
    @NotBlank(message = "El nombre no puede estar vacío.")
    @Size(max = 50, message = "El nombre no puede tener más de 50 caracteres.")
    private String nombre;

    @Column(nullable = false, length = 30)
    @NotBlank(message = "La especie no puede estar vacía.")
    @Size(max = 30, message = "La especie no puede tener más de 30 caracteres.")
    private String especie;

    @Column(length = 50)
    @Size(max = 50, message = "La raza no puede tener más de 50 caracteres.")
    private String raza;

    @NotNull(message = "La edad no puede estar vacía.")
    @Min(value = 0, message = "La edad debe ser un número mayor o igual a 0.")
    private Integer edad;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(nullable = false, length = 30)
    @NotBlank(message = "El estado no puede estar vacío.")
    @Size(max = 30, message = "El estado no puede tener más de 30 caracteres.")
    private String estado;

    @Column(name = "ruta_imagen", length = 1024)
    private String rutaImagen;

    private boolean activo;
}