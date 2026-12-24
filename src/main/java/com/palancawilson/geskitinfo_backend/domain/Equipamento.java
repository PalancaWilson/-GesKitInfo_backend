package com.palancawilson.geskitinfo_backend.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidade JPA de um equipamento do inventário (tabela equipamentos).
 * O código identifica o equipamento (ex.: EQ-001) e é usado nos pedidos.
 */
@Getter @Setter
@Entity @Table(name = "equipamentos")
public class Equipamento {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Código de negócio único do equipamento.
    @Column(nullable = false, unique = true, length = 30)
    private String codigo;

    @Column(nullable = false, length = 160)
    private String nome;

    @Column(length = 80) private String tipo;
    @Column(length = 80) private String categoria;
    @Column(length = 80) private String marca;
    @Column(name = "numero_serie", length = 120) private String numeroSerie;
    @Column(name = "estado_conservacao", length = 60) private String estadoConservacao;
    @Column(columnDefinition = "TEXT") private String observacoes;
    @Column(length = 160) private String localizacao;
    @Column(name = "data_aquisicao", length = 30) private String dataAquisicao;
    @Column(length = 120) private String fornecedor;
    @Column(name = "imagem_uri", columnDefinition = "TEXT") private String imagemUri;
    // Quantidade disponível em stock.
    @Column(nullable = false) private Integer quantidade = 1;
}
