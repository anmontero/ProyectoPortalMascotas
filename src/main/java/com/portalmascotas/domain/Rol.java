package com.portalmascotas.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import lombok.Data;

@Data
@Entity
@Table(name = "rol")
public class Rol implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rol")
    private Integer idRol;

    @Column(name = "nombre", nullable = false, length = 50)
    @NotBlank(message = "El rol no puede estar vacío.")
    @Size(max = 50, message = "El rol no puede tener más de 50 caracteres.")
    private String nombre;

    @Column(name = "descripcion", length = 100)
    @Size(max = 100, message = "La descripción no puede tener más de 100 caracteres.")
    private String descripcion;
}