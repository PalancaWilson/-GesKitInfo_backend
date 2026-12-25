package com.palancawilson.geskitinfo_backend.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

/** F3.1 PEDIDO_EMP_REQ: lista de códigos de equipamento e prazo previsto. */
public record PedidoCreateRequest(
        @NotEmpty(message = "Lista de equipamentos não pode ser vazia") List<@NotBlank(message = "Código de equipamento inválido") String> listaEquipamentos,
        @NotNull(message = "Data prevista é obrigatória")
        @Future(message = "Data prevista deve ser futura") LocalDateTime dataPrevista
) {}