package com.induztek.api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Equivalente a la entidad Room "tipos_prueba". */
@Entity
@Table(name = "tipos_prueba")
public class TipoPrueba {

    public static final int MAX_LARGO = 60;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "El tipo de prueba es obligatorio")
    @Size(max = MAX_LARGO, message = "El nombre no puede superar 60 caracteres")
    @Column(nullable = false, unique = true, length = MAX_LARGO)
    private String nombre;

    public TipoPrueba() {}

    public TipoPrueba(Integer id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}