package com.palancawilson.geskitinfo_backend.dto;

import com.palancawilson.geskitinfo_backend.domain.Equipamento;

/** Representação de equipamento devolvida pela API. */
public record EquipamentoResponse(Long id, String codigo, String nome, String tipo, String categoria,
                                  String marca, String numeroSerie, String estadoConservacao,
                                  String observacoes, String localizacao, String dataAquisicao,
                                  String fornecedor, String imagemUri, Integer quantidade) {
    public static EquipamentoResponse of(Equipamento e) {
        return new EquipamentoResponse(e.getId(), e.getCodigo(), e.getNome(), e.getTipo(), e.getCategoria(),
                e.getMarca(), e.getNumeroSerie(), e.getEstadoConservacao(), e.getObservacoes(),
                e.getLocalizacao(), e.getDataAquisicao(), e.getFornecedor(), e.getImagemUri(), e.getQuantidade());
    }
}
