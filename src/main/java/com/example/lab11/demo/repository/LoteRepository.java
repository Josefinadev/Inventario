package com.example.lab11.demo.repository;


import com.example.lab11.demo.model.Lote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LoteRepository extends JpaRepository<Lote, Long> {
    
    List<Lote> findByProductoId(Long productoId);
    
    List<Lote> findByAlmacen(String almacen);
    
    @Query("SELECT l FROM Lote l WHERE l.fechaVencimiento <= ?1")
    List<Lote> findLotesProximosAVencer(LocalDate fechaLimite);
    
    List<Lote> findByCodigoLoteContaining(String codigoLote);
    Lote findByCodigoLote(String codigoLote);
    
    boolean existsByCodigoLote(String codigoLote);
}