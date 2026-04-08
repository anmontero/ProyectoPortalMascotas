package com.portalmascotas.controller;

import com.portalmascotas.domain.Mascota;
import com.portalmascotas.service.MascotaService;
import jakarta.validation.Valid;
import java.util.Locale;
import java.util.Optional;
import org.springframework.context.MessageSource;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/mascota")
public class MascotaController {

    private final MascotaService mascotaService;
    private final MessageSource messageSource;

    public MascotaController(MascotaService mascotaService, MessageSource messageSource) {
        this.mascotaService = mascotaService;
        this.messageSource = messageSource;
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        var mascotas = mascotaService.getMascotas(false);
        model.addAttribute("mascotas", mascotas);
        model.addAttribute("mascota", new Mascota());
        model.addAttribute("totalMascotas", mascotas.size());
        return "/mascota/listado";
    }

    @GetMapping("/publico")
    public String publico(Model model) {
        var mascotas = mascotaService.getMascotas(true);
        model.addAttribute("mascotas", mascotas);
        model.addAttribute("totalMascotas", mascotas.size());
        return "/mascota/publico";
    }

    @GetMapping("/detalle/{idMascota}")
    public String detalle(@PathVariable("idMascota") Integer idMascota,
            Model model,
            RedirectAttributes redirectAttributes,
            Authentication authentication) {

        Optional<Mascota> mascotaOpt = mascotaService.getMascota(idMascota);
        if (mascotaOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("mascota.error01", null, Locale.getDefault()));
            return "redirect:/mascota/publico";
        }

        model.addAttribute("mascota", mascotaOpt.get());
        model.addAttribute("usuarioAutenticado", authentication != null && authentication.isAuthenticated());
        return "/mascota/detalle";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Mascota mascota,
            BindingResult result,
            @RequestParam MultipartFile imagenFile,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            var mascotas = mascotaService.getMascotas(false);
            model.addAttribute("mascotas", mascotas);
            model.addAttribute("totalMascotas", mascotas.size());
            return mascota.getIdMascota() == null ? "/mascota/listado" : "/mascota/modifica";
        }

        mascotaService.save(mascota, imagenFile);
        redirectAttributes.addFlashAttribute("todoOk",
                messageSource.getMessage("mensaje.actualizado", null, Locale.getDefault()));

        return "redirect:/mascota/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idMascota, RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String detalle = "mensaje.eliminado";
        try {
            mascotaService.delete(idMascota);
        } catch (IllegalArgumentException e) {
            titulo = "error";
            detalle = "mascota.error01";
        } catch (IllegalStateException e) {
            titulo = "error";
            detalle = "mascota.error02";
        } catch (Exception e) {
            titulo = "error";
            detalle = "mascota.error03";
        }
        redirectAttributes.addFlashAttribute(titulo,
                messageSource.getMessage(detalle, null, Locale.getDefault()));
        return "redirect:/mascota/listado";
    }

    @GetMapping("/modificar/{idMascota}")
    public String modificar(@PathVariable("idMascota") Integer idMascota, Model model,
            RedirectAttributes redirectAttributes) {
        Optional<Mascota> mascotaOpt = mascotaService.getMascota(idMascota);
        if (mascotaOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("mascota.error01", null, Locale.getDefault()));
            return "redirect:/mascota/listado";
        }
        model.addAttribute("mascota", mascotaOpt.get());
        return "/mascota/modifica";
    }
}