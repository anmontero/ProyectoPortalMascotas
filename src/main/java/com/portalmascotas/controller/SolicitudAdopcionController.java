package com.portalmascotas.controller;

import com.portalmascotas.domain.SolicitudAdopcion;
import com.portalmascotas.service.MascotaService;
import com.portalmascotas.service.SolicitudAdopcionService;
import com.portalmascotas.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.Locale;
import java.util.Optional;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/solicitud")
public class SolicitudAdopcionController {

    private final SolicitudAdopcionService solicitudAdopcionService;
    private final UsuarioService usuarioService;
    private final MascotaService mascotaService;
    private final MessageSource messageSource;

    public SolicitudAdopcionController(SolicitudAdopcionService solicitudAdopcionService,
            UsuarioService usuarioService,
            MascotaService mascotaService,
            MessageSource messageSource) {
        this.solicitudAdopcionService = solicitudAdopcionService;
        this.usuarioService = usuarioService;
        this.mascotaService = mascotaService;
        this.messageSource = messageSource;
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        var solicitudes = solicitudAdopcionService.getSolicitudes();

        model.addAttribute("solicitudes", solicitudes);
        model.addAttribute("solicitud", new SolicitudAdopcion());
        model.addAttribute("usuarios", usuarioService.getUsuarios(false));
        model.addAttribute("mascotas", mascotaService.getMascotas(false));
        model.addAttribute("totalSolicitudes", solicitudes.size());

        return "/solicitud/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid SolicitudAdopcion solicitud,
            RedirectAttributes redirectAttributes) {

        solicitudAdopcionService.save(solicitud);
        redirectAttributes.addFlashAttribute("todoOk",
                messageSource.getMessage("mensaje.actualizado", null, Locale.getDefault()));

        return "redirect:/solicitud/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idSolicitud, RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String detalle = "mensaje.eliminado";

        try {
            solicitudAdopcionService.delete(idSolicitud);
        } catch (IllegalArgumentException e) {
            titulo = "error";
            detalle = "solicitud.error01";
        } catch (IllegalStateException e) {
            titulo = "error";
            detalle = "solicitud.error02";
        } catch (Exception e) {
            titulo = "error";
            detalle = "solicitud.error03";
        }

        redirectAttributes.addFlashAttribute(titulo,
                messageSource.getMessage(detalle, null, Locale.getDefault()));
        return "redirect:/solicitud/listado";
    }

    @GetMapping("/modificar/{idSolicitud}")
    public String modificar(@PathVariable("idSolicitud") Integer idSolicitud,
            Model model,
            RedirectAttributes redirectAttributes) {

        Optional<SolicitudAdopcion> solicitudOpt = solicitudAdopcionService.getSolicitud(idSolicitud);

        if (solicitudOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("solicitud.error01", null, Locale.getDefault()));
            return "redirect:/solicitud/listado";
        }

        model.addAttribute("solicitud", solicitudOpt.get());
        model.addAttribute("usuarios", usuarioService.getUsuarios(false));
        model.addAttribute("mascotas", mascotaService.getMascotas(false));

        return "/solicitud/modifica";
    }

    @PostMapping("/aprobar")
    public String aprobar(@RequestParam Integer idSolicitud, RedirectAttributes redirectAttributes) {
        try {
            solicitudAdopcionService.aprobar(idSolicitud);
            redirectAttributes.addFlashAttribute("todoOk",
                    messageSource.getMessage("solicitud.aprobada", null, Locale.getDefault()));
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("solicitud.error03", null, Locale.getDefault()));
        }
        return "redirect:/solicitud/listado";
    }

    @PostMapping("/rechazar")
    public String rechazar(@RequestParam Integer idSolicitud, RedirectAttributes redirectAttributes) {
        try {
            solicitudAdopcionService.rechazar(idSolicitud);
            redirectAttributes.addFlashAttribute("todoOk",
                    messageSource.getMessage("solicitud.rechazada", null, Locale.getDefault()));
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("solicitud.error03", null, Locale.getDefault()));
        }
        return "redirect:/solicitud/listado";
    }
}