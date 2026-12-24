package com.palancawilson.geskitinfo_backend.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidade JPA do pedido de empréstimo (tabela pedidos_emprestimo).
 * Agrega os itens pedidos, o estado do ciclo de vida e o histórico de eventos (F3).
 */
@Getter @Setter
@Entity @Table(name = "pedidos_emprestimo")
public class PedidoEmprestimo {
    /** Estados possíveis do pedido, alinhados com o protocolo (PENDENTE/DEVOLVIDO/REPASSADO/ARQUIVADO). */
    public enum Estado { PENDENTE, DEVOLVIDO, REPASSADO, ARQUIVADO }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Código de negócio único do pedido (ex.: PED-2026-001).
    @Column(nullable = false, unique = true, length = 30)
    private String codigo;

    // Dados do requerente (quem pediu).
    @Column(name = "nome_requerente", nullable = false, length = 120)
    private String nomeRequerente;
    @Column(name = "email_requerente", nullable = false, length = 160)
    private String emailRequerente;
    @Column(length = 120) private String departamento;
    @Column(name = "nome_tecnico", length = 120) private String nomeTecnico;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm = LocalDateTime.now();
    @Column(name = "prazo_devolucao")
    private LocalDateTime prazoDevolucao;

    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private Estado estado = Estado.PENDENTE;
    @Column(nullable = false) private boolean atrasada = false;

    // Dados de devolução.
    @Column(name = "devolvido_em") private LocalDateTime devolvidoEm;
    @Column(name = "recebido_por", length = 120) private String recebidoPor;
    @Column(name = "nota_local", length = 160) private String notaLocal;

    // Momento em que o levantamento foi confirmado.
    @Column(name = "levantado_em") private LocalDateTime levantadoEm;

    // Dados de repasse para outro utilizador.
    @Column(name = "codigo_repasse", unique = true, length = 30) private String codigoRepasse;
    @Column(name = "nome_destino_repasse", length = 120) private String nomeDestinoRepasse;
    @Column(name = "email_destino_repasse", length = 160) private String emailDestinoRepasse;
    @Column(name = "repassado_em") private LocalDateTime repassadoEm;
    @Column(name = "modo_repasse", length = 20) private String modoRepasse;

    // Itens do pedido; cascade remove os itens quando o pedido é removido.
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemPedido> itens = new ArrayList<>();

    // Histórico de eventos do pedido, ordenado por data.
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("criadoEm ASC")
    private List<EventoPedido> eventos = new ArrayList<>();

    /** Regista um evento no histórico do pedido. */
    public void adicionarEvento(String descricao) {
        EventoPedido e = new EventoPedido();
        e.setPedido(this);
        e.setDescricao(descricao);
        eventos.add(e);
    }
}
