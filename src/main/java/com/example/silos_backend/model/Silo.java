package com.example.silos_backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "silos")
public class Silo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private Integer granjaId;
    private Double capacidadTotal;
    private Double cantidadDisponible;
    private Double porcentajeLlenado;
    private String tipoAlimento;
    private String estado;

    public Silo() {}

    public Silo(Integer granjaId, Double capacidadTotal, Double cantidadDisponible,
                Double porcentajeLlenado, String tipoAlimento, String estado) {
        this.granjaId = granjaId;
        this.capacidadTotal = capacidadTotal;
        this.cantidadDisponible = cantidadDisponible;
        this.porcentajeLlenado = porcentajeLlenado;
        this.tipoAlimento = tipoAlimento;
        this.estado = estado;
    }

    // Getters y Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getGranjaId() { return granjaId; }
    public void setGranjaId(Integer granjaId) { this.granjaId = granjaId; }

    public Double getCapacidadTotal() { return capacidadTotal; }
    public void setCapacidadTotal(Double capacidadTotal) { this.capacidadTotal = capacidadTotal; }

    public Double getCantidadDisponible() { return cantidadDisponible; }
    public void setCantidadDisponible(Double cantidadDisponible) { this.cantidadDisponible = cantidadDisponible; }

    public Double getPorcentajeLlenado() { return porcentajeLlenado; }
    public void setPorcentajeLlenado(Double porcentajeLlenado) { this.porcentajeLlenado = porcentajeLlenado; }

    public String getTipoAlimento() { return tipoAlimento; }
    public void setTipoAlimento(String tipoAlimento) { this.tipoAlimento = tipoAlimento; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}