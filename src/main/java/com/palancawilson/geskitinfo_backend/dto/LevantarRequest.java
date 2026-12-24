package com.palancawilson.geskitinfo_backend.dto;

import jakarta.validation.constraints.NotNull;

/** F3.2 LEVANTAR_REQ: confirma levantamento pelo dono do pedido. */
public record LevantarRequest(@NotNull(message = "userId é obrigatório") Long userId) {}
