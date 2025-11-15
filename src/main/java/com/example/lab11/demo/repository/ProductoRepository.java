package com.example.lab11.demo.repository;


import com.example.lab11.demo.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    
    List<Producto> findByCategoria(String categoria);
    
    @Query("SELECT p FROM Producto p WHERE p.nombre LIKE %?1%")
    List<Producto> findByNombreContaining(String nombre);
    
    List<Producto> findByUnidadMedida(String unidadMedida);
    
    boolean existsByNombreAndCategoria(String nombre, String categoria);
}