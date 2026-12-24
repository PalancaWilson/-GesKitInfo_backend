package com.palancawilson.geskitinfo_backend.dto;

import com.palancawilson.geskitinfo_backend.domain.ItemPedido;

/** Item de um pedido na resposta. */
public record ItemPedidoResponse(String codigoEquipamento, String nomeEquipamento, String tipoProblema, String descricaoProblema) {
    public static ItemPedidoResponse of(ItemPedido i) {
        return new ItemPedidoResponse(i.getEquipamento().getCodigo(), i.getEquipamento().getNome(),
                i.getTipoProblema(), i.getDescricaoProblema());
    }
}
