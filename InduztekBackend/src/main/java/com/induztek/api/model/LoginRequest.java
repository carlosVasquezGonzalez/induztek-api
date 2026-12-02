package com.induztek.api.model;

import jakarta.validation.constraints.NotBlank;

/** Cuerpo del login: { "usuario": "gerente", "password": "1234" } */
public record LoginRequest(
        @NotBlank String usuario,
        @NotBlank String password
) {}