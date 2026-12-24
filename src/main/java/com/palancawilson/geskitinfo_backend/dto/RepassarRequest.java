package com.palancawilson.geskitinfo_backend.dto;

import jakarta.validation.constraints.NotBlank;

/** Pedido de repasse de um empréstimo para outro utilizador. */
public record RepassarRequest(
        @NotBlank(message = "nomeDestino é obrigatório") String nomeDestino,
        @NotBlank(message = "emailDestino é obrigatório") String emailDestino,
        @NotBlank(message = "modo é obrigatório") String modo
) {}
