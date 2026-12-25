package com.palancawilson.geskitinfo_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Actualização de nome e departamento do utilizador autenticado. */
public record PerfilUpdateRequest(
        @NotBlank(message = "Nome obrigatório")
        @Size(min = 2, max = 100, message = "Nome deve ter entre 2 e 100 caracteres") String nome,
        @NotBlank(message = "Departamento obrigatório")
        @Size(min = 2, max = 100, message = "Departamento deve ter entre 2 e 100 caracteres") String departamento) {}