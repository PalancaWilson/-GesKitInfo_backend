package com.palancawilson.geskitinfo_backend.dto;

import jakarta.validation.constraints.NotBlank;

/** Actualização de nome e departamento do utilizador autenticado. */
public record PerfilUpdateRequest(
        @NotBlank(message = "Nome obrigatório") String nome,
        @NotBlank(message = "Departamento obrigatório") String departamento) {}
