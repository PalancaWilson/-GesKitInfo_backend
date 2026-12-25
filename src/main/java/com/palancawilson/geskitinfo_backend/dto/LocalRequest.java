package com.palancawilson.geskitinfo_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Pedido de criação/atualização de local. */
public record LocalRequest(
        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 120, message = "Nome deve ter no máximo 120 caracteres") String nome,
        @NotBlank(message = "Tipo é obrigatório")
        @Size(max = 60, message = "Tipo deve ter no máximo 60 caracteres") String tipo,
        @Size(max = 500, message = "Detalhes devem ter no máximo 500 caracteres") String detalhes,
        @Size(max = 100, message = "Criador deve ter no máximo 100 caracteres") String criador
) {}