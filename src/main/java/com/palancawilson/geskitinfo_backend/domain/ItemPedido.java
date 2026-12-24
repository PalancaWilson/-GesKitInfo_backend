package com.palancawilson.geskitinfo_backend.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Linha de um pedido (tabela itens_pedido): liga um pedido a um equipamento.
 * Pode registar um problema reportado no ato de devolução.
 */
@Getter @Setter
@Entity @Table(name = "itens_pedido")
public class ItemPedido {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Pedido a que este item pertence.
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id")
    private PedidoEmprestimo pedido;

    // Equipamento solicitado neste item.
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "equipamento_id")
    private Equipamento equipamento;

    // Informação opcional de problema reportado.
    @Column(name = "tipo_problema", length = 120)
    private String tipoProblema;

    @Column(name = "descricao_problema", columnDefinition = "TEXT")
    private String descricaoProblema;
}
