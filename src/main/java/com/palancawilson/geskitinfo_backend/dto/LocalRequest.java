package com.palancawilson.geskitinfo_backend.dto;

import jakarta.validation.constraints.NotBlank;

/** Pedido de criação/atualização de local. */
public record LocalRequest(
        @NotBlank(message = "nome é obrigatório") String nome,
        @NotBlank(message = "tipo é obrigatório") String tipo,
        String detalhes,
        String criador
) {}
