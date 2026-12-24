package com.palancawilson.geskitinfo_backend.validation;

import com.palancawilson.geskitinfo_backend.exception.ApiException;
import org.springframework.http.HttpStatus;

import java.util.regex.Pattern;

/** Regras partilhadas de validação de email institucional e palavra-passe. */
public final class ValidacaoCredenciais {

    public static final String DOMINIO_EMAIL = "@isptec.co.ao";
    public static final String REGEX_EMAIL = "^[^\\s@]+@isptec\\.co\\.ao$";
    public static final String REGEX_SENHA = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z]).{8,}$";
    public static final String MENSAGEM_EMAIL = "Utilize o email institucional @isptec.co.ao.";
    public static final String MENSAGEM_SENHA =
            "A palavra-passe deve ter pelo menos 8 caracteres, incluindo maiúscula, minúscula e dígito.";

    private static final Pattern EMAIL = Pattern.compile(REGEX_EMAIL, Pattern.CASE_INSENSITIVE);
    private static final Pattern SENHA = Pattern.compile(REGEX_SENHA);

    private ValidacaoCredenciais() {}

    public static String validarEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "E_VALIDACAO", "Email é obrigatório.");
        }
        String normalizado = email.trim().toLowerCase();
        if (!EMAIL.matcher(normalizado).matches()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "E_VALIDACAO", MENSAGEM_EMAIL);
        }
        return normalizado;
    }

    public static String validarSenhaForte(String senha) {
        if (senha == null || !SENHA.matcher(senha).matches()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "E_VALIDACAO", MENSAGEM_SENHA);
        }
        return senha;
    }
}
