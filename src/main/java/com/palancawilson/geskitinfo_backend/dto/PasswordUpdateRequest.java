package com.palancawilson.geskitinfo_backend.dto;

import com.palancawilson.geskitinfo_backend.validation.ValidacaoCredenciais;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Alteração de palavra-passe do utilizador autenticado. */
public record PasswordUpdateRequest(
        @NotBlank(message = "Palavra-passe atual obrigatória") String palavraPasseAtual,
        @NotBlank(message = "Nova palavra-passe obrigatória")
        @Pattern(regexp = ValidacaoCredenciais.REGEX_SENHA,
                message = ValidacaoCredenciais.MENSAGEM_SENHA) String novaPalavraPasse) {}
