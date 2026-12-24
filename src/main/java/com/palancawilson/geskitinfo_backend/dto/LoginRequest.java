package com.palancawilson.geskitinfo_backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Pedido de login (F2 LOGIN_REQ). */
public record LoginRequest(
        @Email(message = "email inválido") @NotBlank(message = "email é obrigatório") String email,
        @NotBlank(message = "palavraPasse é obrigatória") String palavraPasse
) {}
