package com.induztek.api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Equivalente a la entidad Room "clientes". */
@Entity
@Table(name = "clientes")
public class Cliente {

    public static final int MAX_LARGO = 60;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "El nombre del cliente es obligatorio")
    @Size(max = MAX_LARGO, message = "El nombre no puede superar 60 caracteres")
    @Column(nullable = false, unique = true, length = MAX_LARGO)
    private String nombre;

    public Cliente() {}

    public Cliente(Integer id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}