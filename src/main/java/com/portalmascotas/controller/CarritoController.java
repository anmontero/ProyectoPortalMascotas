package com.portalmascotas.controller;

import com.portalmascotas.domain.CarritoItem;
import com.portalmascotas.domain.OrdenCompra;
import com.portalmascotas.domain.Producto;
import com.portalmascotas.domain.Usuario;
import com.portalmascotas.service.CorreoService;
import com.portalmascotas.service.OrdenCompraService;
import com.portalmascotas.service.ProductoService;
import com.portalmascotas.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/carrito")
public class CarritoController {

    private final ProductoService productoService;
    private final OrdenCompraService ordenCompraService;
    private final UsuarioService usuarioService;
    private final CorreoService correoService;

    public CarritoController(ProductoService productoService,
            OrdenCompraService ordenCompraService,
            UsuarioService usuarioService,
            CorreoService correoService) {
        this.productoService = productoService;
        this.ordenCompraService = ordenCompraService;
        this.usuarioService = usuarioService;
        this.correoService = correoService;
    }

    @SuppressWarnings("unchecked")
    private List<CarritoItem> obtenerCarrito(HttpSession session) {
        Object obj = session.getAttribute("carrito");
        if (obj == null) {
            List<CarritoItem> carrito = new ArrayList<>();
            session.setAttribute("carrito", carrito);
            return carrito;
        }
        return (List<CarritoItem>) obj;
    }

    @GetMapping("/ver")
    public String verCarrito(HttpSession session, Model model) {
        List<CarritoItem> carrito = obtenerCarrito(session);
        BigDecimal total = BigDecimal.ZERO;

        for (CarritoItem item : carrito) {
            total = total.add(item.getSubtotal());
        }

        model.addAttribute("carrito", carrito);
        model.addAttribute("totalCarrito", total);

        return "/carrito/carrito";
    }

    @PostMapping("/agregar")
    public String agregar(@RequestParam Integer idProducto,
            @RequestParam(defaultValue = "1") Integer cantidad,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Optional<Producto> productoOpt = productoService.getProducto(idProducto);

        if (productoOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "El accesorio no existe.");
            return "redirect:/producto/catalogo";
        }

        if (cantidad == null || cantidad < 1) {
            redirectAttributes.addFlashAttribute("error", "La cantidad debe ser mayor o igual a 1.");
            return "redirect:/producto/detalle-publico/" + idProducto;
        }

        Producto producto = productoOpt.get();

        if (!producto.isActivo()) {
            redirectAttributes.addFlashAttribute("error", "El accesorio no está disponible.");
            return "redirect:/producto/catalogo";
        }

        if (producto.getExistencias() == null || producto.getExistencias() < 1) {
            redirectAttributes.addFlashAttribute("error", "No hay existencias disponibles para este accesorio.");
            return "redirect:/producto/detalle-publico/" + idProducto;
        }

        List<CarritoItem> carrito = obtenerCarrito(session);

        boolean encontrado = false;

        for (CarritoItem item : carrito) {
            if (item.getIdProducto().equals(idProducto)) {
                int nuevaCantidad = item.getCantidad() + cantidad;

                if (nuevaCantidad > producto.getExistencias()) {
                    redirectAttributes.addFlashAttribute("error",
                            "No puede agregar más de " + producto.getExistencias() + " unidades de este accesorio.");
                    return "redirect:/carrito/ver";
                }

                item.setCantidad(nuevaCantidad);
                encontrado = true;
                break;
            }
        }

        if (!encontrado) {
            if (cantidad > producto.getExistencias()) {
                redirectAttributes.addFlashAttribute("error",
                        "No puede agregar más de " + producto.getExistencias() + " unidades de este accesorio.");
                return "redirect:/producto/detalle-publico/" + idProducto;
            }

            CarritoItem item = new CarritoItem();
            item.setIdProducto(producto.getIdProducto());
            item.setDescripcion(producto.getDescripcion());
            item.setPrecio(producto.getPrecio());
            item.setCantidad(cantidad);
            item.setRutaImagen(producto.getRutaImagen());
            carrito.add(item);
        }

        session.setAttribute("carrito", carrito);
        redirectAttributes.addFlashAttribute("todoOk", "Accesorio agregado al carrito.");
        return "redirect:/carrito/ver";
    }

    @PostMapping("/actualizar")
    public String actualizar(@RequestParam Integer idProducto,
            @RequestParam Integer cantidad,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Optional<Producto> productoOpt = productoService.getProducto(idProducto);

        if (productoOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "El accesorio no existe.");
            return "redirect:/carrito/ver";
        }

        if (cantidad == null || cantidad < 1) {
            redirectAttributes.addFlashAttribute("error", "La cantidad debe ser mayor o igual a 1.");
            return "redirect:/carrito/ver";
        }

        Producto producto = productoOpt.get();

        if (producto.getExistencias() == null || producto.getExistencias() < 1) {
            redirectAttributes.addFlashAttribute("error", "No hay existencias disponibles para este accesorio.");
            return "redirect:/carrito/ver";
        }

        if (cantidad > producto.getExistencias()) {
            redirectAttributes.addFlashAttribute("error",
                    "No puede actualizar a más de " + producto.getExistencias() + " unidades.");
            return "redirect:/carrito/ver";
        }

        List<CarritoItem> carrito = obtenerCarrito(session);

        for (CarritoItem item : carrito) {
            if (item.getIdProducto().equals(idProducto)) {
                item.setCantidad(cantidad);
                break;
            }
        }

        session.setAttribute("carrito", carrito);
        redirectAttributes.addFlashAttribute("todoOk", "Carrito actualizado.");
        return "redirect:/carrito/ver";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idProducto,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        List<CarritoItem> carrito = obtenerCarrito(session);
        carrito.removeIf(item -> item.getIdProducto().equals(idProducto));

        session.setAttribute("carrito", carrito);
        redirectAttributes.addFlashAttribute("todoOk", "Accesorio eliminado del carrito.");
        return "redirect:/carrito/ver";
    }

    @PostMapping("/confirmar")
    public String confirmar(HttpSession session,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        List<CarritoItem> carrito = obtenerCarrito(session);

        if (carrito.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "El carrito está vacío.");
            return "redirect:/carrito/ver";
        }

        Optional<Usuario> usuarioOpt = usuarioService.getUsuarioPorUsername(authentication.getName());

        if (usuarioOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "No se encontró el usuario autenticado.");
            return "redirect:/carrito/ver";
        }

        try {
            OrdenCompra orden = ordenCompraService.crearOrdenDesdeCarrito(usuarioOpt.get(), carrito);
            session.setAttribute("carrito", new ArrayList<CarritoItem>());

            try {
                correoService.enviarConfirmacionOrden(usuarioOpt.get(), orden);
            } catch (Exception e) {
            }

            redirectAttributes.addFlashAttribute("todoOk", "La orden de compra fue generada correctamente.");
            return "redirect:/orden/mis-ordenes";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/carrito/ver";
        }
    }
}