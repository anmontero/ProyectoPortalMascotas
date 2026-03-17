package com.portalmascotas.controller;

import com.portalmascotas.domain.DetalleOrden;
import com.portalmascotas.domain.OrdenCompra;
import com.portalmascotas.service.DetalleOrdenService;
import com.portalmascotas.service.OrdenCompraService;
import com.portalmascotas.service.ProductoService;
import jakarta.validation.Valid;
import java.util.Locale;
import java.util.Optional;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class DetalleOrdenController {

    private final DetalleOrdenService detalleOrdenService;
    private final OrdenCompraService ordenCompraService;
    private final ProductoService productoService;
    private final MessageSource messageSource;

    public DetalleOrdenController(DetalleOrdenService detalleOrdenService,
            OrdenCompraService ordenCompraService,
            ProductoService productoService,
            MessageSource messageSource) {
        this.detalleOrdenService = detalleOrdenService;
        this.ordenCompraService = ordenCompraService;
        this.productoService = productoService;
        this.messageSource = messageSource;
    }

    @PostMapping("/detalle/guardar")
    public String guardar(@Valid DetalleOrden detalleOrden, RedirectAttributes redirectAttributes) {
        Integer idOrden = detalleOrden.getOrdenCompra().getIdOrden();

        try {
            detalleOrdenService.save(detalleOrden);
            redirectAttributes.addFlashAttribute("todoOk",
                    messageSource.getMessage("mensaje.actualizado", null, Locale.getDefault()));
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("detalle.error03", null, Locale.getDefault()));
        }

        return "redirect:/orden/detalles/" + idOrden;
    }

    @PostMapping("/detalle/eliminar")
    public String eliminar(Integer idDetalle, Integer idOrden, RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String detalle = "mensaje.eliminado";

        try {
            detalleOrdenService.delete(idDetalle);
        } catch (IllegalArgumentException e) {
            titulo = "error";
            detalle = "detalle.error01";
        } catch (IllegalStateException e) {
            titulo = "error";
            detalle = "detalle.error02";
        } catch (Exception e) {
            titulo = "error";
            detalle = "detalle.error03";
        }

        redirectAttributes.addFlashAttribute(titulo,
                messageSource.getMessage(detalle, null, Locale.getDefault()));

        return "redirect:/orden/detalles/" + idOrden;
    }

    @GetMapping("/detalle/modificar/{idDetalle}")
    public String modificar(@PathVariable("idDetalle") Integer idDetalle,
            Model model,
            RedirectAttributes redirectAttributes) {

        Optional<DetalleOrden> detalleOpt = detalleOrdenService.getDetalle(idDetalle);

        if (detalleOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("detalle.error01", null, Locale.getDefault()));
            return "redirect:/orden/listado";
        }

        DetalleOrden detalleOrden = detalleOpt.get();
        Optional<OrdenCompra> ordenOpt = ordenCompraService.getOrden(detalleOrden.getOrdenCompra().getIdOrden());

        if (ordenOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("orden.error01", null, Locale.getDefault()));
            return "redirect:/orden/listado";
        }

        model.addAttribute("detalleOrden", detalleOrden);
        model.addAttribute("orden", ordenOpt.get());
        model.addAttribute("productos", productoService.getProductos(false));

        return "/detalle/modifica";
    }
}