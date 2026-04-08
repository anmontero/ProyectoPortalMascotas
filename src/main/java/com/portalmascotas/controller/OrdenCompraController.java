package com.portalmascotas.controller;

import com.portalmascotas.domain.DetalleOrden;
import com.portalmascotas.domain.OrdenCompra;
import com.portalmascotas.domain.Usuario;
import com.portalmascotas.service.DetalleOrdenService;
import com.portalmascotas.service.OrdenCompraService;
import com.portalmascotas.service.ProductoService;
import com.portalmascotas.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.Locale;
import java.util.Optional;
import org.springframework.context.MessageSource;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/orden")
public class OrdenCompraController {

    private final OrdenCompraService ordenCompraService;
    private final UsuarioService usuarioService;
    private final ProductoService productoService;
    private final DetalleOrdenService detalleOrdenService;
    private final MessageSource messageSource;

    public OrdenCompraController(OrdenCompraService ordenCompraService,
            UsuarioService usuarioService,
            ProductoService productoService,
            DetalleOrdenService detalleOrdenService,
            MessageSource messageSource) {
        this.ordenCompraService = ordenCompraService;
        this.usuarioService = usuarioService;
        this.productoService = productoService;
        this.detalleOrdenService = detalleOrdenService;
        this.messageSource = messageSource;
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        var ordenes = ordenCompraService.getOrdenes();
        model.addAttribute("ordenes", ordenes);
        model.addAttribute("ordenCompra", new OrdenCompra());
        model.addAttribute("usuarios", usuarioService.getUsuarios(false));
        model.addAttribute("totalOrdenes", ordenes.size());
        return "/orden/listado";
    }

    @GetMapping("/mis-ordenes")
    public String misOrdenes(Authentication authentication, Model model, RedirectAttributes redirectAttributes) {
        Optional<Usuario> usuarioOpt = usuarioService.getUsuarioPorUsername(authentication.getName());

        if (usuarioOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "No se encontró el usuario autenticado.");
            return "redirect:/";
        }

        Usuario usuario = usuarioOpt.get();
        var ordenes = ordenCompraService.getOrdenesPorUsuario(usuario.getIdUsuario());

        model.addAttribute("ordenes", ordenes);
        model.addAttribute("totalOrdenes", ordenes.size());

        return "/orden/mis-ordenes";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid OrdenCompra ordenCompra, RedirectAttributes redirectAttributes) {
        ordenCompraService.save(ordenCompra);
        redirectAttributes.addFlashAttribute("todoOk",
                messageSource.getMessage("mensaje.actualizado", null, Locale.getDefault()));
        return "redirect:/orden/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(Integer idOrden, RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String detalle = "mensaje.eliminado";

        try {
            ordenCompraService.delete(idOrden);
        } catch (IllegalArgumentException e) {
            titulo = "error";
            detalle = "orden.error01";
        } catch (IllegalStateException e) {
            titulo = "error";
            detalle = "orden.error02";
        } catch (Exception e) {
            titulo = "error";
            detalle = "orden.error03";
        }

        redirectAttributes.addFlashAttribute(titulo,
                messageSource.getMessage(detalle, null, Locale.getDefault()));
        return "redirect:/orden/listado";
    }

    @GetMapping("/modificar/{idOrden}")
    public String modificar(@PathVariable("idOrden") Integer idOrden,
            Model model,
            RedirectAttributes redirectAttributes) {

        Optional<OrdenCompra> ordenOpt = ordenCompraService.getOrden(idOrden);

        if (ordenOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("orden.error01", null, Locale.getDefault()));
            return "redirect:/orden/listado";
        }

        model.addAttribute("ordenCompra", ordenOpt.get());
        model.addAttribute("usuarios", usuarioService.getUsuarios(false));
        return "/orden/modifica";
    }

    @GetMapping("/detalles/{idOrden}")
    public String detalles(@PathVariable("idOrden") Integer idOrden,
            Model model,
            RedirectAttributes redirectAttributes) {

        Optional<OrdenCompra> ordenOpt = ordenCompraService.getOrden(idOrden);

        if (ordenOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("orden.error01", null, Locale.getDefault()));
            return "redirect:/orden/listado";
        }

        OrdenCompra orden = ordenOpt.get();
        DetalleOrden detalleOrden = new DetalleOrden();
        detalleOrden.setOrdenCompra(orden);

        model.addAttribute("orden", orden);
        model.addAttribute("detalles", detalleOrdenService.getDetallesPorOrden(idOrden));
        model.addAttribute("detalleOrden", detalleOrden);
        model.addAttribute("productos", productoService.getProductos(false));
        model.addAttribute("totalDetalles", detalleOrdenService.getDetallesPorOrden(idOrden).size());

        return "/detalle/listado";
    }
}