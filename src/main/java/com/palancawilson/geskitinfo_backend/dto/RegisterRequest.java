package com.palancawilson.geskitinfo_backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Pedido de registo (F1 REGISTAR_REQ). */
public record RegisterRequest(
        @NotBlank(message = "nome é obrigatório") String nome,
        @Email(message = "email inválido") @NotBlank(message = "email é obrigatório") String email,
        @NotBlank(message = "palavraPasse é obrigatória") @Size(min = 6, message = "palavraPasse deve ter pelo menos 6 caracteres") String palavraPasse,
        @NotBlank(message = "departamento é obrigatório") String departamento
) {}
