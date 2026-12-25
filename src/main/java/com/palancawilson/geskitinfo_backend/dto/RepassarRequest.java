package com.palancawilson.geskitinfo_backend.dto;

import com.palancawilson.geskitinfo_backend.validation.ValidacaoCredenciais;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Pedido de repasse de um empréstimo para outro utilizador. */
public record RepassarRequest(
        @NotBlank(message = "Nome do destino é obrigatório")
        @Size(max = 100, message = "Nome deve ter no máximo 100 caracteres") String nomeDestino,
        @NotBlank(message = "Email do destino é obrigatório")
        @Pattern(regexp = ValidacaoCredenciais.REGEX_EMAIL, flags = Pattern.Flag.CASE_INSENSITIVE,
                message = ValidacaoCredenciais.MENSAGEM_EMAIL) String emailDestino,
        @NotBlank(message = "Modo é obrigatório")
        @Pattern(regexp = "^(?i)(ONLINE|OFFLINE)$", message = "Modo deve ser ONLINE ou OFFLINE") String modo
) {}