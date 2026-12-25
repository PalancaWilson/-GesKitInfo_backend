package com.palancawilson.geskitinfo_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Pedido de devolução de um empréstimo. */
public record DevolverRequest(
        @NotBlank(message = "Recebido por é obrigatório")
        @Size(max = 100, message = "Nome deve ter no máximo 100 caracteres") String recebidoPor
) {}