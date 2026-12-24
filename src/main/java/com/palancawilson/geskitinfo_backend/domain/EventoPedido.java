package com.palancawilson.geskitinfo_backend.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Evento/auditoria de um pedido (tabela eventos_pedido).
 * Guarda o histórico de ações (registo, levantamento, repasse, devolução, etc.).
 */
@Entity @Table(name = "eventos_pedido")
public class EventoPedido {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Pedido dono deste evento.
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id")
    private PedidoEmprestimo pedido;

    // Descrição legível da ação ocorrida.
    @Column(nullable = false, length = 500)
    private String descricao;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public PedidoEmprestimo getPedido() { return pedido; }
    public void setPedido(PedidoEmprestimo pedido) { this.pedido = pedido; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
}
