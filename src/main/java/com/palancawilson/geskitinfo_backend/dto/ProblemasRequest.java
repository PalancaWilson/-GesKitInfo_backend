package com.palancawilson.geskitinfo_backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Actualização de problemas reportados nos itens de um pedido. */
public record ProblemasRequest(@NotEmpty(message = "Lista de itens é obrigatória") List<@Valid ItemProblema> itens) {
    public record ItemProblema(
            @NotBlank(message = "Código do equipamento é obrigatório") String codigoEquipamento,
            @NotBlank(message = "Tipo de problema é obrigatório")
            @Size(max = 60, message = "Tipo de problema deve ter no máximo 60 caracteres") String tipoProblema,
            @Size(max = 500, message = "Descrição deve ter no máximo 500 caracteres") String descricaoProblema) {}
}