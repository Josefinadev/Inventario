package com.example.lab11.demo.controller;

import com.example.lab11.demo.model.FichaTecnica;
import com.example.lab11.demo.model.Lote;
import com.example.lab11.demo.model.Producto;
import com.example.lab11.demo.service.FichaTecnicaService;
import com.example.lab11.demo.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.Optional;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/productos")
public class ProductoController {
    
    @Autowired
    private ProductoService productoService;
    
    @Autowired
    private FichaTecnicaService fichaTecnicaService;
    
    @GetMapping
    public String listarProductos(@RequestParam(value = "q", required = false) String q,
                                  @RequestParam(value = "categoria", required = false) String categoria,
                                  Model model) {
        List<Producto> productos;

        boolean hasQ = q != null && !q.isBlank();
        boolean hasCategoria = categoria != null && !categoria.isBlank();

        if (hasQ && hasCategoria) {
            // buscar por nombre y filtrar por categoría
            productos = productoService.findByNombreContaining(q).stream()
                    .filter(p -> categoria.equals(p.getCategoria()))
                    .toList();
        } else if (hasQ) {
            productos = productoService.findByNombreContaining(q);
        } else if (hasCategoria) {
            productos = productoService.findByCategoria(categoria);
        } else {
            productos = productoService.findAll();
        }

        model.addAttribute("productos", productos);
        model.addAttribute("q", q);
        model.addAttribute("categoria", categoria);
        return "productos/list";
    }
    
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("producto", new Producto());
        return "productos/form";
    }
    
    @PostMapping("/guardar")
    public String guardarProducto(@Valid @ModelAttribute Producto producto, 
                                 BindingResult result, 
                                 RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "productos/form";
        }
        
        // Validar duplicados solo si es un producto nuevo
        if (producto.getId() == null && productoService.existsByNombreAndCategoria(producto.getNombre(), producto.getCategoria())) {
            result.rejectValue("nombre", "error.producto", "Ya existe un producto con este nombre y categoría");
            return "productos/form";
        }
        
        productoService.save(producto);
        redirectAttributes.addFlashAttribute("success", "Producto guardado exitosamente");
        return "redirect:/productos";
    }
    
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Producto> producto = productoService.findById(id);
        if (producto.isPresent()) {
            model.addAttribute("producto", producto.get());
            return "productos/form";
        }
        redirectAttributes.addFlashAttribute("error", "Producto no encontrado");
        return "redirect:/productos";
    }
    
    @GetMapping("/eliminar/{id}")
    public String eliminarProducto(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (productoService.existsById(id)) {
            productoService.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Producto eliminado exitosamente");
        } else {
            redirectAttributes.addFlashAttribute("error", "Producto no encontrado");
        }
        return "redirect:/productos";
    }
    
    @GetMapping("/detalle/{id}")
    public String verDetalleProducto(@PathVariable Long id, Model model) {
        Optional<Producto> producto = productoService.findById(id);
        if (producto.isPresent()) {
            Producto p = producto.get();

            List<Lote> lotes = p.getLotes() != null ? p.getLotes() : new ArrayList<>();

            int totalLotes = lotes.size();
            int totalStock = lotes.stream()
                    .mapToInt(l -> l.getCantidadDisponible() != null ? l.getCantidadDisponible() : 0)
                    .sum();

            long porVencerCount = lotes.stream()
                    .filter(l -> l.getFechaVencimiento() != null && l.getFechaVencimiento().isBefore(LocalDate.now().plusDays(30)))
                    .count();

            double valorTotal = (p.getPrecioUnitario() != null ? p.getPrecioUnitario() : 0.0) * totalStock;

            model.addAttribute("producto", p);
            model.addAttribute("lotes", lotes);
            model.addAttribute("totalLotes", totalLotes);
            model.addAttribute("totalStock", totalStock);
            model.addAttribute("porVencerCount", porVencerCount);
            model.addAttribute("valorTotal", valorTotal);

            
            FichaTecnica fichaTecnica = p.getFichaTecnica();
            model.addAttribute("fichaTecnica", fichaTecnica);

            return "productos/detalle";
        }
        return "redirect:/productos";
    }
    
    @PostMapping("/{id}/ficha-tecnica")
    public String guardarFichaTecnica(@PathVariable Long id,
                                  @ModelAttribute("fichaTecnica") FichaTecnica dto,
                                  BindingResult result,
                                  @RequestParam(name = "pesoNeto", required = false) String pesoNetoStr,
                                  RedirectAttributes redirectAttributes) {

    Producto producto = productoService.findById(id)
            .orElse(null);

    if (producto == null) {
        redirectAttributes.addFlashAttribute("error", "Producto no encontrado");
        return "redirect:/productos";
    }

    // Buscar la ficha existente REAL
    FichaTecnica existente = fichaTecnicaService.findByProductoId(id);

    // Si ya existe, copiar los datos sobre el objeto manejado por JPA
    if (existente != null) {
        existente.setDescripcion(dto.getDescripcion());
        existente.setFabricante(dto.getFabricante());
        existente.setPesoNeto(dto.getPesoNeto());

        existente.setProducto(producto);
        producto.setFichaTecnica(existente);

        fichaTecnicaService.save(existente);
    }
    else {
        dto.setProducto(producto);
        producto.setFichaTecnica(dto);

        fichaTecnicaService.save(dto);
    }

    redirectAttributes.addFlashAttribute("success", "Ficha técnica guardada exitosamente");
    return "redirect:/productos/detalle/" + id;
}

}