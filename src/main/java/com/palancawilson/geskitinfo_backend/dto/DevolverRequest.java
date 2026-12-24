package com.palancawilson.geskitinfo_backend.dto;

import jakarta.validation.constraints.NotBlank;

/** Pedido de devolução de um empréstimo. */
public record DevolverRequest(
        @NotBlank(message = "recebidoPor é obrigatório") String recebidoPor
) {}
