package com.palancawilson.geskitinfo_backend.dto;

import com.palancawilson.geskitinfo_backend.domain.Utilizador;

/** Representação pública de utilizador (sem palavra-passe). */
public record UtilizadorResponse(Long id, String nome, String email, String departamento, String papel) {
    public static UtilizadorResponse of(Utilizador u) {
        return new UtilizadorResponse(u.getId(), u.getNome(), u.getEmail(), u.getDepartamento(), u.getPapel().name());
    }
}
