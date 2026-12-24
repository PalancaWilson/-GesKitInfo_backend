package com.palancawilson.geskitinfo_backend.dto;

import com.palancawilson.geskitinfo_backend.validation.ValidacaoCredenciais;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Pedido de registo (F1 REGISTAR_REQ). */
public record RegisterRequest(
        @NotBlank(message = "Nome é obrigatório") String nome,
        @NotBlank(message = "Email é obrigatório")
        @Pattern(regexp = ValidacaoCredenciais.REGEX_EMAIL, flags = Pattern.Flag.CASE_INSENSITIVE,
                message = ValidacaoCredenciais.MENSAGEM_EMAIL) String email,
        @NotBlank(message = "Palavra-passe é obrigatória")
        @Pattern(regexp = ValidacaoCredenciais.REGEX_SENHA,
                message = ValidacaoCredenciais.MENSAGEM_SENHA) String palavraPasse,
        @NotBlank(message = "Departamento é obrigatório") String departamento
) {}
