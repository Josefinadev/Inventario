package com.example.lab11.demo.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "fichas_tecnicas")
public class FichaTecnica {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(columnDefinition = "TEXT")
    private String descripcion;
    
    @Column(length = 100)
    private String fabricante;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal pesoNeto;
    
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "producto_id", unique = true)
    private Producto producto;
    
    // Constructores
    public FichaTecnica() {}
    
    public FichaTecnica(String descripcion, String fabricante, BigDecimal pesoNeto, Producto producto) {
        this.descripcion = descripcion;
        this.fabricante = fabricante;
        this.pesoNeto = pesoNeto;
        this.producto = producto;
    }
    
    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    
    public String getFabricante() { return fabricante; }
    public void setFabricante(String fabricante) { this.fabricante = fabricante; }
    
    public BigDecimal getPesoNeto() { return pesoNeto; }
    public void setPesoNeto(BigDecimal pesoNeto) { this.pesoNeto = pesoNeto; }
    
    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) { this.producto = producto; }
}