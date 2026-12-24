package com.palancawilson.geskitinfo_backend.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidade JPA de um local (tabela locais) associado a lembretes/devoluções.
 * Pode ser um ponto GPS ou uma zona Wi-Fi.
 */
@Getter @Setter
@Entity @Table(name = "locais")
public class Local {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nome único do local.
    @Column(nullable = false, unique = true, length = 120)
    private String nome;

    // Tipo do local: "GPS" ou "Wi-Fi".
    @Column(nullable = false, length = 20)
    private String tipo;

    @Column(columnDefinition = "TEXT")
    private String detalhes;

    @Column(length = 120)
    private String criador;
}
