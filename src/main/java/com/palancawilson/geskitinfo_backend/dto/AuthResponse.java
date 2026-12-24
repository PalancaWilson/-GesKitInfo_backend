package com.palancawilson.geskitinfo_backend.dto;

/** Resposta de login bem-sucedido (F2 LOGIN_OK). */
public record AuthResponse(String token, String expiraEm, Long userId, String nome, String email, String departamento, String papel) {}
