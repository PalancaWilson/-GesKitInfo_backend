package com.palancawilson.geskitinfo_backend.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

/** F3.1 PEDIDO_EMP_REQ: lista de códigos de equipamento e prazo previsto. */
public record PedidoCreateRequest(
        @NotEmpty(message = "listaEquipamentos não pode ser vazia") List<String> listaEquipamentos,
        @NotNull(message = "dataPrevista é obrigatória") LocalDateTime dataPrevista
) {}
