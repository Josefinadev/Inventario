package com.example.lab11.demo.service;

import com.example.lab11.demo.model.FichaTecnica;
import com.example.lab11.demo.model.Producto;
import com.example.lab11.demo.repository.FichaTecnicaRepository;
import com.example.lab11.demo.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class FichaTecnicaService {

    @Autowired
    private FichaTecnicaRepository fichaTecnicaRepository;

    @Autowired
    private ProductoRepository productoRepository;

    public FichaTecnica save(FichaTecnica fichaTecnica) {
        return fichaTecnicaRepository.save(fichaTecnica);
    }

    public Optional<FichaTecnica> findById(Long id) {
        return fichaTecnicaRepository.findById(id);
    }

    public FichaTecnica findByProductoId(Long productoId) {
        return fichaTecnicaRepository.findByProductoId(productoId);
    }

    public void deleteById(Long id) {
        fichaTecnicaRepository.deleteById(id);
    }

    public boolean existsByProductoId(Long productoId) {
        return fichaTecnicaRepository.existsByProductoId(productoId);
    }

    @Transactional
    public FichaTecnica saveOrUpdateForProducto(Long productoId, FichaTecnica dto) {
        Producto producto = productoRepository.findById(productoId).orElse(null);
        if (producto == null) {
            throw new IllegalArgumentException("Producto no encontrado: " + productoId);
        }

        FichaTecnica existente = fichaTecnicaRepository.findByProductoId(productoId);
        if (existente != null) {
            existente.setDescripcion(dto.getDescripcion());
            existente.setFabricante(dto.getFabricante());
            existente.setPesoNeto(dto.getPesoNeto());
            existente.setProducto(producto);
            return fichaTecnicaRepository.save(existente);
        } else {
            dto.setProducto(producto);
            return fichaTecnicaRepository.save(dto);
        }
    }
}