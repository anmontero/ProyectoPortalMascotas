package com.portalmascotas.service;

import com.portalmascotas.domain.Mascota;
import com.portalmascotas.domain.OrdenCompra;
import com.portalmascotas.domain.Usuario;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class CorreoService {

    private final JavaMailSender mailSender;

    public CorreoService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void enviarConfirmacionSolicitud(Usuario usuario, Mascota mascota) {
        if (usuario == null || usuario.getCorreo() == null || usuario.getCorreo().isBlank()) {
            return;
        }

        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setTo(usuario.getCorreo());
        mensaje.setSubject("Confirmación de solicitud de adopción");
        mensaje.setText(
                "Hola " + usuario.getNombre() + ",\n\n"
                + "Su solicitud de adopción fue registrada correctamente.\n\n"
                + "Mascota: " + mascota.getNombre() + "\n"
                + "Estado inicial: Pendiente\n\n"
                + "Gracias por utilizar PortalMascotas."
        );

        mailSender.send(mensaje);
    }

    public void enviarConfirmacionOrden(Usuario usuario, OrdenCompra orden) {
        if (usuario == null || usuario.getCorreo() == null || usuario.getCorreo().isBlank()) {
            return;
        }

        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setTo(usuario.getCorreo());
        mensaje.setSubject("Confirmación de orden de compra");
        mensaje.setText(
                "Hola " + usuario.getNombre() + ",\n\n"
                + "Su orden de compra fue registrada correctamente.\n\n"
                + "Número de orden: " + orden.getIdOrden() + "\n"
                + "Estado inicial: " + orden.getEstado() + "\n"
                + "Total: " + orden.getTotal() + "\n\n"
                + "Gracias por utilizar PortalMascotas."
        );

        mailSender.send(mensaje);
    }
}