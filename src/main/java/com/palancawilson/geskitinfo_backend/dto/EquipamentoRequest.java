package com.palancawilson.geskitinfo_backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Pedido de criação de equipamento. */
public record EquipamentoRequest(
        @NotBlank(message = "Código é obrigatório")
        @Size(max = 30, message = "Código deve ter no máximo 30 caracteres")
        @Pattern(regexp = "^[A-Za-z0-9._-]+$", message = "Código contém caracteres inválidos") String codigo,
        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 120, message = "Nome deve ter no máximo 120 caracteres") String nome,
        @Size(max = 60, message = "Tipo deve ter no máximo 60 caracteres") String tipo,
        @Size(max = 60, message = "Categoria deve ter no máximo 60 caracteres") String categoria,
        @Size(max = 80, message = "Marca deve ter no máximo 80 caracteres") String marca,
        @Size(max = 80, message = "Número de série deve ter no máximo 80 caracteres") String numeroSerie,
        @Size(max = 40, message = "Estado de conservação deve ter no máximo 40 caracteres") String estadoConservacao,
        @Size(max = 500, message = "Observações devem ter no máximo 500 caracteres") String observacoes,
        @Size(max = 120, message = "Localização deve ter no máximo 120 caracteres") String localizacao,
        @Pattern(regexp = "^$|^\\d{4}-\\d{2}-\\d{2}$", message = "Data de aquisição deve estar no formato AAAA-MM-DD") String dataAquisicao,
        @Size(max = 120, message = "Fornecedor deve ter no máximo 120 caracteres") String fornecedor,
        @Size(max = 500, message = "URI da imagem deve ter no máximo 500 caracteres") String imagemUri,
        @NotNull(message = "Quantidade é obrigatória")
        @Min(value = 1, message = "Quantidade deve ser pelo menos 1")
        @Max(value = 9999, message = "Quantidade inválida") Integer quantidade
) {}