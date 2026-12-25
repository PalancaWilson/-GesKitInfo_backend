package com.palancawilson.geskitinfo_backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** F3.2 LEVANTAR_REQ: confirma levantamento pelo dono do pedido. */
public record LevantarRequest(
        @NotNull(message = "userId é obrigatório")
        @Positive(message = "userId inválido") Long userId) {}