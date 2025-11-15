package com.example.lab11.demo.controller;

import com.example.lab11.demo.model.Lote;
import com.example.lab11.demo.model.Producto;
import com.example.lab11.demo.service.LoteService;
import com.example.lab11.demo.service.ProductoService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.util.Optional;
import java.beans.PropertyEditorSupport;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.web.bind.WebDataBinder;

@Controller
@RequestMapping("/lotes")
public class LoteController {

    @Autowired
    private LoteService loteService;

    @Autowired
    private ProductoService productoService;

    @GetMapping("/nuevo/{productoId}")
    public String mostrarFormularioNuevo(@PathVariable Long productoId, Model model, RedirectAttributes redirectAttributes) {
        Optional<Producto> producto = productoService.findById(productoId);

        if (producto.isPresent()) {
            Lote lote = new Lote();
            lote.setProducto(producto.get());
            model.addAttribute("lote", lote);
            return "lotes/form";
        }

        redirectAttributes.addFlashAttribute("error", "Producto no encontrado");
        return "redirect:/productos";
    }
    @PostMapping("/guardar")
    public String guardarLote(@Valid @ModelAttribute Lote lote,
                              BindingResult result,
                              HttpServletRequest request,
                              Model model,
                              RedirectAttributes redirectAttributes) {

        // Asegurar que el producto exista
        Long productoId = lote.getProducto() != null ? lote.getProducto().getId() : null;

        if (productoId != null) {
            productoService.findById(productoId).ifPresent(lote::setProducto);
        }
        
        // Read producto.id from request parameters if binding didn't create nested product
        if (productoId == null) {
            String pid = request.getParameter("producto.id");
            if (pid == null) {
                pid = request.getParameter("productoId");
            }
            if (pid != null && !pid.isBlank()) {
                try {
                    productoId = Long.parseLong(pid);
                    productoService.findById(productoId).ifPresent(lote::setProducto);
                } catch (NumberFormatException nfe) {
                    // ignore, will be handled by validation / missing product
                }
            }
        }

        if (result.hasErrors()) {
            model.addAttribute("lote", lote);
            return "lotes/form";
        }

        
        if (lote.getProducto() == null) {
            result.rejectValue("producto", "error.lote", "Producto inválido o no especificado");
            model.addAttribute("lote", lote);
            return "lotes/form";
        }

        
        if (lote.getCodigoLote() != null) {
            Lote existente = loteService.findByCodigoLote(lote.getCodigoLote());

            if (existente != null && (lote.getId() == null || !existente.getId().equals(lote.getId()))) {
                result.rejectValue("codigoLote", "error.lote", "Ya existe un lote con este código");
                model.addAttribute("lote", lote);
                return "lotes/form";
            }
        }

        // Guardar lote
        try {
            loteService.save(lote);
            redirectAttributes.addFlashAttribute("success", "Lote guardado exitosamente");
        } catch (Exception ex) {
            model.addAttribute("error", "Error al guardar el lote: " + ex.getMessage());
            model.addAttribute("lote", lote);
            return "lotes/form";
        }

        return "redirect:/productos/detalle/" + (lote.getProducto() != null ? lote.getProducto().getId() : "");
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Lote> lote = loteService.findById(id);

        if (lote.isPresent()) {
            model.addAttribute("lote", lote.get());
            return "lotes/form";
        }

        redirectAttributes.addFlashAttribute("error", "Lote no encontrado");
        return "redirect:/productos";
    }

    // -----------------------------------------------------------
    // ELIMINAR LOTE
    // -----------------------------------------------------------
    @GetMapping("/eliminar/{id}")
    public String eliminarLote(@PathVariable Long id, RedirectAttributes redirectAttributes) {

        Optional<Lote> lote = loteService.findById(id);

        if (lote.isPresent()) {
            Long productoId = lote.get().getProducto().getId();
            loteService.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Lote eliminado exitosamente");
            return "redirect:/productos/detalle/" + productoId;
        }

        redirectAttributes.addFlashAttribute("error", "Lote no encontrado");
        return "redirect:/productos";
    }

    @GetMapping("/proximos-vencer")
    public String listarLotesProximosAVencer(Model model) {
        model.addAttribute("lotes", loteService.findLotesProximosAVencer());
        return "lotes/proximos-vencer";
    }

    @InitBinder
    public void initBinder(WebDataBinder binder) {

        // Limpia los strings (convierte "" a null)
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));

        // Maneja LocalDate
        binder.registerCustomEditor(LocalDate.class, new PropertyEditorSupport() {

            @Override
            public void setAsText(String text) {
                if (text == null || text.trim().isEmpty()) {
                    setValue(null);
                    return;
                }

                try {
                    setValue(LocalDate.parse(text));
                } catch (DateTimeParseException ex) {
                    setValue(null);
                }
            }

            @Override
            public String getAsText() {
                Object val = getValue();
                return (val != null) ? val.toString() : "";
            }
        });
    }
}
