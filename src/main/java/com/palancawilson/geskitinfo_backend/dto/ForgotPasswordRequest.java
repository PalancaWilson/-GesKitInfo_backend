package com.palancawilson.geskitinfo_backend.dto;

import jakarta.validation.constraints.NotBlank;

/** Pedido de recuperação de palavra-passe por email (preparado, desativado sem SMTP). */
public record ForgotPasswordRequest(@NotBlank(message = "Email obrigatório") String email) {}
