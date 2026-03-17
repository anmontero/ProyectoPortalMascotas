package com.portalmascotas.controller;

import com.portalmascotas.domain.Rol;
import com.portalmascotas.service.RolService;
import jakarta.validation.Valid;
import java.util.Locale;
import java.util.Optional;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/rol")
public class RolController {

    private final RolService rolService;
    private final MessageSource messageSource;

    public RolController(RolService rolService, MessageSource messageSource) {
        this.rolService = rolService;
        this.messageSource = messageSource;
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        var roles = rolService.getRoles();
        model.addAttribute("roles", roles);
        model.addAttribute("rol", new Rol());
        model.addAttribute("totalRoles", roles.size());
        return "/rol/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Rol rol,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            var roles = rolService.getRoles();
            model.addAttribute("roles", roles);
            model.addAttribute("totalRoles", roles.size());
            return rol.getIdRol() == null ? "/rol/listado" : "/rol/modifica";
        }

        rolService.save(rol);
        redirectAttributes.addFlashAttribute("todoOk",
                messageSource.getMessage("mensaje.actualizado", null, Locale.getDefault()));
        return "redirect:/rol/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idRol, RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String detalle = "mensaje.eliminado";
        try {
            rolService.delete(idRol);
        } catch (IllegalArgumentException e) {
            titulo = "error";
            detalle = "role.error01";
        } catch (IllegalStateException e) {
            titulo = "error";
            detalle = "role.error02";
        } catch (Exception e) {
            titulo = "error";
            detalle = "role.error03";
        }
        redirectAttributes.addFlashAttribute(titulo,
                messageSource.getMessage(detalle, null, Locale.getDefault()));
        return "redirect:/rol/listado";
    }

    @GetMapping("/modificar/{idRol}")
    public String modificar(@PathVariable("idRol") Integer idRol, Model model,
            RedirectAttributes redirectAttributes) {
        Optional<Rol> rolOpt = rolService.getRol(idRol);
        if (rolOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("role.error01", null, Locale.getDefault()));
            return "redirect:/rol/listado";
        }
        model.addAttribute("rol", rolOpt.get());
        return "/rol/modifica";
    }
}