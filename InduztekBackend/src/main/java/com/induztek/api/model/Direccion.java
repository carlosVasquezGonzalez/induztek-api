package com.induztek.api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Equivalente a la entidad Room "direcciones": una instalación de un cliente.
 * Un cliente puede tener varias direcciones, pero no la misma dirección repetida.
 */
@Entity
@Table(name = "direcciones",
        uniqueConstraints = @UniqueConstraint(columnNames = {"cliente_id", "texto"}))
public class Direccion {

    public static final int MAX_LARGO = 120;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** FK -> clientes.id */
    @NotNull(message = "El cliente es obligatorio")
    @Column(name = "cliente_id", nullable = false)
    private Integer clienteId;

    @NotBlank(message = "La dirección es obligatoria")
    @Size(max = MAX_LARGO, message = "La dirección no puede superar 120 caracteres")
    @Column(nullable = false, length = MAX_LARGO)
    private String texto;

    /** Solo para que MySQL cree la clave foranea; no se envia en el JSON. */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", insertable = false, updatable = false)
    private Cliente cliente;

    public Direccion() {}

    public Direccion(Integer id, Integer clienteId, String texto) {
        this.id = id;
        this.clienteId = clienteId;
        this.texto = texto;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getClienteId() { return clienteId; }
    public void setClienteId(Integer clienteId) { this.clienteId = clienteId; }

    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }
}