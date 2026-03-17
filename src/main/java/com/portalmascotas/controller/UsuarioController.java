package com.portalmascotas.controller;

import com.portalmascotas.domain.Usuario;
import com.portalmascotas.service.RolService;
import com.portalmascotas.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuario")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final RolService rolService;
    private final MessageSource messageSource;

    public UsuarioController(UsuarioService usuarioService, RolService rolService, MessageSource messageSource) {
        this.usuarioService = usuarioService;
        this.rolService = rolService;
        this.messageSource = messageSource;
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        var usuarios = usuarioService.getUsuarios(false);
        var roles = rolService.getRoles();

        model.addAttribute("usuarios", usuarios);
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("rolesDisponibles", roles);
        model.addAttribute("rolesUsuarioIds", new ArrayList<Integer>());
        model.addAttribute("totalUsuarios", usuarios.size());

        return "/usuario/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Usuario usuario,
            BindingResult result,
            @RequestParam(required = false) Integer[] rolesSeleccionados,
            @RequestParam MultipartFile imagenFile,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            var usuarios = usuarioService.getUsuarios(false);
            var roles = rolService.getRoles();

            List<Integer> rolesUsuarioIds = usuario.getRoles() != null
                    ? usuario.getRoles().stream().map(r -> r.getIdRol()).toList()
                    : new ArrayList<>();

            model.addAttribute("usuarios", usuarios);
            model.addAttribute("rolesDisponibles", roles);
            model.addAttribute("rolesUsuarioIds", rolesUsuarioIds);
            model.addAttribute("totalUsuarios", usuarios.size());

            return usuario.getIdUsuario() == null ? "/usuario/listado" : "/usuario/modifica";
        }

        String titulo = "todoOk";
        String detalle = "mensaje.actualizado";

        try {
            usuarioService.save(usuario, rolesSeleccionados, imagenFile);
        } catch (IllegalStateException e) {
            titulo = "error";
            detalle = "usuario.error04";
        } catch (Exception e) {
            titulo = "error";
            detalle = "usuario.error03";
        }

        redirectAttributes.addFlashAttribute(titulo,
                messageSource.getMessage(detalle, null, Locale.getDefault()));

        return "redirect:/usuario/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idUsuario, RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String detalle = "mensaje.eliminado";
        try {
            usuarioService.delete(idUsuario);
        } catch (IllegalArgumentException e) {
            titulo = "error";
            detalle = "usuario.error01";
        } catch (IllegalStateException e) {
            titulo = "error";
            detalle = "usuario.error02";
        } catch (Exception e) {
            titulo = "error";
            detalle = "usuario.error03";
        }
        redirectAttributes.addFlashAttribute(titulo,
                messageSource.getMessage(detalle, null, Locale.getDefault()));
        return "redirect:/usuario/listado";
    }

    @GetMapping("/modificar/{idUsuario}")
    public String modificar(@PathVariable("idUsuario") Integer idUsuario, Model model,
            RedirectAttributes redirectAttributes) {

        Optional<Usuario> usuarioOpt = usuarioService.getUsuario(idUsuario);
        if (usuarioOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("usuario.error01", null, Locale.getDefault()));
            return "redirect:/usuario/listado";
        }

        Usuario usuario = usuarioOpt.get();
        List<Integer> rolesUsuarioIds = usuario.getRoles().stream()
                .map(r -> r.getIdRol())
                .toList();

        model.addAttribute("usuario", usuario);
        model.addAttribute("rolesDisponibles", rolService.getRoles());
        model.addAttribute("rolesUsuarioIds", rolesUsuarioIds);

        return "/usuario/modifica";
    }
}