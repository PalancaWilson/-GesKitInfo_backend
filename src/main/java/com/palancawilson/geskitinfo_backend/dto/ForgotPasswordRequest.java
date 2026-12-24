package com.palancawilson.geskitinfo_backend.dto;

import com.palancawilson.geskitinfo_backend.validation.ValidacaoCredenciais;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Pedido de recuperação de palavra-passe por email (preparado, desativado sem SMTP). */
public record ForgotPasswordRequest(
        @NotBlank(message = "Email obrigatório")
        @Pattern(regexp = ValidacaoCredenciais.REGEX_EMAIL, flags = Pattern.Flag.CASE_INSENSITIVE,
                message = ValidacaoCredenciais.MENSAGEM_EMAIL) String email) {}
