package com.portalmascotas.controller;

import com.portalmascotas.domain.RegistroUsuario;
import com.portalmascotas.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    public AuthController(UsuarioService usuarioService, MessageSource messageSource) {
        this.usuarioService = usuarioService;
        this.messageSource = messageSource;
    }

    @GetMapping("/login")
    public String login() {
        return "/login";
    }

    @GetMapping("/registro")
    public String registro(Model model) {
        model.addAttribute("registroUsuario", new RegistroUsuario());
        return "/registro";
    }

    @PostMapping("/registro")
    public String registrar(@Valid RegistroUsuario registroUsuario,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("registroUsuario", registroUsuario);
            return "/registro";
        }

        try {
            usuarioService.registrarUsuario(registroUsuario);
            redirectAttributes.addFlashAttribute("todoOk",
                    messageSource.getMessage("mensaje.actualizado", null, Locale.getDefault()));
            return "redirect:/login";
        } catch (IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("registroUsuario", registroUsuario);
            return "/registro";
        }
    }
}