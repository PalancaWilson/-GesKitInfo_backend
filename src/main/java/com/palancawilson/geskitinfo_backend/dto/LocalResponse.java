package com.palancawilson.geskitinfo_backend.dto;

import com.palancawilson.geskitinfo_backend.domain.Local;

/** Representação de local. */
public record LocalResponse(Long id, String nome, String tipo, String detalhes, String criador) {
    public static LocalResponse of(Local l) {
        return new LocalResponse(l.getId(), l.getNome(), l.getTipo(), l.getDetalhes(), l.getCriador());
    }
}
