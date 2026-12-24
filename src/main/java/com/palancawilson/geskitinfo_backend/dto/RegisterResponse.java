package com.palancawilson.geskitinfo_backend.dto;

/** Resposta de registo bem-sucedido (F1 REGISTAR_OK). Não cria sessão. */
public record RegisterResponse(Long userId, String nome, String email, String departamento, String papel) {}
