package com.palancawilson.geskitinfo_backend.dto;

import jakarta.validation.constraints.NotBlank;

/** Alteração de palavra-passe do utilizador autenticado. */
public record PasswordUpdateRequest(
        @NotBlank(message = "Palavra-passe atual obrigatória") String palavraPasseAtual,
        @NotBlank(message = "Nova palavra-passe obrigatória") String novaPalavraPasse) {}
