package com.example.lab11.demo.repository;

import com.example.lab11.demo.model.FichaTecnica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FichaTecnicaRepository extends JpaRepository<FichaTecnica, Long> {
    
    FichaTecnica findByProductoId(Long productoId);
    
    boolean existsByProductoId(Long productoId);
}