package com.palancawilson.geskitinfo_backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/** Pedido de criação de equipamento. */
public record EquipamentoRequest(
        @NotBlank(message = "codigo é obrigatório") String codigo,
        @NotBlank(message = "nome é obrigatório") String nome,
        String tipo, String categoria, String marca, String numeroSerie,
        String estadoConservacao, String observacoes, String localizacao,
        String dataAquisicao, String fornecedor, String imagemUri,
        @Min(value = 0, message = "quantidade inválida") Integer quantidade
) {}
