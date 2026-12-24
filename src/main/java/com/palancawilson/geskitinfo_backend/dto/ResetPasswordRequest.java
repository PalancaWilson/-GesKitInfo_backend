package com.palancawilson.geskitinfo_backend.dto;

import com.palancawilson.geskitinfo_backend.validation.ValidacaoCredenciais;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Redefinição de palavra-passe com token (preparado, desativado sem SMTP). */
public record ResetPasswordRequest(
        @NotBlank(message = "Token obrigatório") String token,
        @NotBlank(message = "Nova palavra-passe obrigatória")
        @Pattern(regexp = ValidacaoCredenciais.REGEX_SENHA,
                message = ValidacaoCredenciais.MENSAGEM_SENHA) String novaPalavraPasse) {}
