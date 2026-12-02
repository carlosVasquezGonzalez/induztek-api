package com.induztek.api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

/**
 * Equivalente a la entidad Room "visitas".
 * Guarda los ids (claves foraneas) y tambien el texto legible, que completa el servicio.
 */
@Entity
@Table(name = "visitas")
public class Visita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** FK -> clientes.id */
    @NotNull(message = "El cliente es obligatorio")
    @Column(name = "cliente_id", nullable = false)
    private Integer clienteId;

    /** FK -> direcciones.id */
    @NotNull(message = "La dirección es obligatoria")
    @Column(name = "direccion_id", nullable = false)
    private Integer direccionId;

    /** FK -> users.id (el técnico que hizo la visita) */
    @NotNull(message = "El técnico es obligatorio")
    @Column(name = "tecnico_id", nullable = false)
    private Integer tecnicoId;

    /** Fecha en milisegundos, igual que en la app. Si no se envía, se usa la hora actual. */
    @Column(nullable = false)
    private Long fecha;

    // Texto legible: lo calcula el servicio, el cliente no lo envía.
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String clienteNombre;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String direccionTexto;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String tecnicoNombre;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String fechaTexto;

    // Relaciones de solo lectura: hacen que MySQL cree las claves foraneas.
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", insertable = false, updatable = false)
    private Cliente cliente;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "direccion_id", insertable = false, updatable = false)
    private Direccion direccion;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tecnico_id", insertable = false, updatable = false)
    private User tecnico;

    public Visita() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getClienteId() { return clienteId; }
    public void setClienteId(Integer clienteId) { this.clienteId = clienteId; }

    public Integer getDireccionId() { return direccionId; }
    public void setDireccionId(Integer direccionId) { this.direccionId = direccionId; }

    public Integer getTecnicoId() { return tecnicoId; }
    public void setTecnicoId(Integer tecnicoId) { this.tecnicoId = tecnicoId; }

    public Long getFecha() { return fecha; }
    public void setFecha(Long fecha) { this.fecha = fecha; }

    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }

    public String getDireccionTexto() { return direccionTexto; }
    public void setDireccionTexto(String direccionTexto) { this.direccionTexto = direccionTexto; }

    public String getTecnicoNombre() { return tecnicoNombre; }
    public void setTecnicoNombre(String tecnicoNombre) { this.tecnicoNombre = tecnicoNombre; }

    public String getFechaTexto() { return fechaTexto; }
    public void setFechaTexto(String fechaTexto) { this.fechaTexto = fechaTexto; }
}