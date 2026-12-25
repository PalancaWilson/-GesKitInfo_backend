package com.palancawilson.geskitinfo_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Pedido de criação de notificação. */
public record NotificacaoRequest(
        @NotBlank(message = "Mensagem é obrigatória")
        @Size(max = 500, message = "Mensagem deve ter no máximo 500 caracteres") String mensagem) {}