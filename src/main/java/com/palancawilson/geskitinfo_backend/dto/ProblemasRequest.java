package com.palancawilson.geskitinfo_backend.dto;

import java.util.List;

/** Actualização de problemas reportados nos itens de um pedido. */
public record ProblemasRequest(List<ItemProblema> itens) {
    public record ItemProblema(String codigoEquipamento, String tipoProblema, String descricaoProblema) {}
}
