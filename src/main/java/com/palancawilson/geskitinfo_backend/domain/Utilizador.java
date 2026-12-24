package com.palancawilson.geskitinfo_backend.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

/**
 * Entidade JPA que representa um utilizador do sistema (tabela utilizadores).
 * Mapeia os dados de registo/autenticação do protocolo (F1/F2).
 */
@Getter @Setter
@Entity @Table(name = "utilizadores")
public class Utilizador {
    /** Perfil de acesso: SOLICITANTE (pede empréstimos) ou TECNICO (gere/levanta). */
    public enum Papel { SOLICITANTE, TECNICO }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    // Email único, usado como identificador de login.
    @Column(nullable = false, unique = true, length = 160)
    private String email;

    @Column(nullable = false, length = 120)
    private String departamento;

    // Guardado como texto (STRING) para corresponder ao CHECK da BD.
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private Papel papel;

    // Nunca se guarda a palavra-passe em claro; apenas o hash BCrypt.
    @Column(name = "palavra_passe_hash", nullable = false)
    private String palavraPasseHash;

    // Permite desativar a conta sem a apagar.
    @Column(nullable = false)
    private boolean ativo = true;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm = LocalDateTime.now();
}
