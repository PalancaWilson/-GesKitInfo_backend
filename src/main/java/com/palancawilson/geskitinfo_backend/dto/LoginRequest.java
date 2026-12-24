package com.palancawilson.geskitinfo_backend.dto;

import com.palancawilson.geskitinfo_backend.validation.ValidacaoCredenciais;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Pedido de login (F2 LOGIN_REQ). */
public record LoginRequest(
        @NotBlank(message = "Email é obrigatório")
        @Pattern(regexp = ValidacaoCredenciais.REGEX_EMAIL, flags = Pattern.Flag.CASE_INSENSITIVE,
                message = ValidacaoCredenciais.MENSAGEM_EMAIL) String email,
        @NotBlank(message = "Palavra-passe é obrigatória") String palavraPasse
) {}
