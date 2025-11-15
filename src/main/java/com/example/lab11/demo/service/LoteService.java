package com.example.lab11.demo.service;

import com.example.lab11.demo.model.Lote;
import com.example.lab11.demo.repository.LoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class LoteService {
    
    @Autowired
    private LoteRepository loteRepository;
    
    public List<Lote> findAll() {
        return loteRepository.findAll();
    }
    
    public Optional<Lote> findById(Long id) {
        return loteRepository.findById(id);
    }
    
    public Lote save(Lote lote) {
        return loteRepository.save(lote);
    }
    
    public void deleteById(Long id) {
        loteRepository.deleteById(id);
    }
    
    public List<Lote> findByProductoId(Long productoId) {
        return loteRepository.findByProductoId(productoId);
    }
    
    public List<Lote> findLotesProximosAVencer() {
        LocalDate fechaLimite = LocalDate.now().plusMonths(1);
        return loteRepository.findLotesProximosAVencer(fechaLimite);
    }
    
    public List<Lote> findByAlmacen(String almacen) {
        return loteRepository.findByAlmacen(almacen);
    }
    
    public boolean existsByCodigoLote(String codigoLote) {
        return loteRepository.existsByCodigoLote(codigoLote);
    }

    public Lote findByCodigoLote(String codigoLote) {
        return loteRepository.findByCodigoLote(codigoLote);
    }
}