package com.portalmascotas.domain;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegistroUsuario {

    @NotBlank(message = "El nombre no puede estar vacío.")
    @Size(max = 50, message = "El nombre no puede tener más de 50 caracteres.")
    private String nombre;

    @NotBlank(message = "Los apellidos no pueden estar vacíos.")
    @Size(max = 50, message = "Los apellidos no pueden tener más de 50 caracteres.")
    private String apellidos;

    @NotBlank(message = "El username no puede estar vacío.")
    @Size(max = 50, message = "El username no puede tener más de 50 caracteres.")
    private String username;

    @NotBlank(message = "El correo no puede estar vacío.")
    @Email(message = "El correo no tiene un formato válido.")
    @Size(max = 100, message = "El correo no puede tener más de 100 caracteres.")
    private String correo;

    @NotBlank(message = "La contraseña no puede estar vacía.")
    @Size(min = 4, max = 255, message = "La contraseña debe tener entre 4 y 255 caracteres.")
    private String password;

    @Size(max = 20, message = "El teléfono no puede tener más de 20 caracteres.")
    private String telefono;
}