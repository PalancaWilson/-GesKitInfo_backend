package com.palancawilson.geskitinfo_backend.dto;

import jakarta.validation.constraints.NotBlank;

/** Redefinição de palavra-passe com token (preparado, desativado sem SMTP). */
public record ResetPasswordRequest(
        @NotBlank(message = "Token obrigatório") String token,
        @NotBlank(message = "Nova palavra-passe obrigatória") String novaPalavraPasse) {}
