package com.induztek.api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Equivalente a la entidad Room "equipos_prueba": un equipo probado durante una visita.
 * La foto NO se guarda en la BD: imageUri es solo la ruta del archivo en el telefono.
 */
@Entity
@Table(name = "equipos_prueba")
public class EquipoPrueba {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** FK -> visitas.id */
    @NotNull(message = "La visita es obligatoria")
    @Column(name = "visita_id", nullable = false)
    private Integer visitaId;

    @NotBlank(message = "El código del equipo es obligatorio")
    @Size(min = 3, max = 50, message = "El código debe tener entre 3 y 50 caracteres")
    @Column(nullable = false, length = 50)
    private String codigoEquipo;

    /** FK -> tipos_equipo.id */
    @NotNull(message = "El tipo de equipo es obligatorio")
    @Column(name = "tipo_equipo_id", nullable = false)
    private Integer tipoEquipoId;

    /** FK -> tipos_prueba.id */
    @NotNull(message = "El tipo de prueba es obligatorio")
    @Column(name = "tipo_prueba_id", nullable = false)
    private Integer tipoPruebaId;

    @NotBlank(message = "El resultado es obligatorio")
    @Size(max = 200, message = "El resultado no puede superar 200 caracteres")
    @Column(nullable = false, length = 200)
    private String resultado;

    @Size(max = 500, message = "Las observaciones no pueden superar 500 caracteres")
    @Column(length = 500)
    private String observaciones;

    /** Ruta del archivo de la foto en el telefono (opcional). */
    @Column(length = 500)
    private String imageUri;

    // Texto legible: lo calcula el servicio, el cliente no lo envía.
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String tipoEquipoNombre;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String tipoPruebaNombre;

    // Relaciones de solo lectura: hacen que MySQL cree las claves foraneas.
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "visita_id", insertable = false, updatable = false)
    private Visita visita;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tipo_equipo_id", insertable = false, updatable = false)
    private TipoEquipo tipoEquipo;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tipo_prueba_id", insertable = false, updatable = false)
    private TipoPrueba tipoPrueba;

    public EquipoPrueba() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getVisitaId() { return visitaId; }
    public void setVisitaId(Integer visitaId) { this.visitaId = visitaId; }

    public String getCodigoEquipo() { return codigoEquipo; }
    public void setCodigoEquipo(String codigoEquipo) { this.codigoEquipo = codigoEquipo; }

    public Integer getTipoEquipoId() { return tipoEquipoId; }
    public void setTipoEquipoId(Integer tipoEquipoId) { this.tipoEquipoId = tipoEquipoId; }

    public Integer getTipoPruebaId() { return tipoPruebaId; }
    public void setTipoPruebaId(Integer tipoPruebaId) { this.tipoPruebaId = tipoPruebaId; }

    public String getResultado() { return resultado; }
    public void setResultado(String resultado) { this.resultado = resultado; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public String getImageUri() { return imageUri; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }

    public String getTipoEquipoNombre() { return tipoEquipoNombre; }
    public void setTipoEquipoNombre(String tipoEquipoNombre) { this.tipoEquipoNombre = tipoEquipoNombre; }

    public String getTipoPruebaNombre() { return tipoPruebaNombre; }
    public void setTipoPruebaNombre(String tipoPruebaNombre) { this.tipoPruebaNombre = tipoPruebaNombre; }
}