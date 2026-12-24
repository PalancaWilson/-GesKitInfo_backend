package com.palancawilson.geskitinfo_backend.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

/**
 * Sessão de autenticação (tabela sessoes_token).
 * Guarda o hash do JWT emitido para permitir logout e revogação no servidor.
 */
@Getter @Setter
@Entity @Table(name = "sessoes_token")
public class SessaoToken {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Dono da sessão.
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "utilizador_id")
    private Utilizador utilizador;

    // Hash SHA-256 do token (nunca o token em claro).
    @Column(name = "token_hash", nullable = false, unique = true, length = 128)
    private String tokenHash;

    @Column(name = "expira_em", nullable = false)
    private LocalDateTime expiraEm;

    // Marcado a true no logout para invalidar a sessão.
    @Column(nullable = false)
    private boolean revogado = false;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm = LocalDateTime.now();
}
