package com.induztek.api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Equivalente a la entidad Room "users" de la app Induztek.
 * El JSON expone "tipoUsuarioId" igual que en Android; la relacion ManyToOne
 * solo existe para que MySQL cree la clave foranea hacia tipo_usuarios.
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "El nombre es obligatorio")
    @Column(nullable = false)
    private String nombre;

    @NotBlank(message = "El usuario es obligatorio")
    @Size(min = 3, max = 30, message = "El usuario debe tener entre 3 y 30 caracteres")
    @Column(nullable = false, unique = true, length = 30)
    private String usuario;

    /** Solo para fines academicos (sin hash). No se devuelve en las respuestas. */
    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 4, message = "La contraseña debe tener al menos 4 caracteres")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = false)
    private String password;

    /** Ruta de la foto de perfil (el archivo vive en el telefono). */
    private String profileImageUri;

    /** FK -> tipo_usuarios.id */
    @NotNull(message = "El tipo de usuario es obligatorio")
    @Column(name = "tipo_usuario_id", nullable = false)
    private Integer tipoUsuarioId;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tipo_usuario_id", insertable = false, updatable = false)
    private TipoUsuario tipoUsuario;

    public User() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getProfileImageUri() { return profileImageUri; }
    public void setProfileImageUri(String profileImageUri) { this.profileImageUri = profileImageUri; }

    public Integer getTipoUsuarioId() { return tipoUsuarioId; }
    public void setTipoUsuarioId(Integer tipoUsuarioId) { this.tipoUsuarioId = tipoUsuarioId; }
}