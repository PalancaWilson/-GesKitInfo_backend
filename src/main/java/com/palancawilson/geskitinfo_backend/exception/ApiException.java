package com.palancawilson.geskitinfo_backend.exception;

import org.springframework.http.HttpStatus;

/** Exceção de negócio que carrega o código de erro do protocolo e o HTTP status. */
public class ApiException extends RuntimeException {
    private final String codigo;
    private final HttpStatus status;

    public ApiException(HttpStatus status, String codigo, String motivo) {
        super(motivo);
        this.status = status;
        this.codigo = codigo;
    }

    public String getCodigo() { return codigo; }
    public HttpStatus getStatus() { return status; }
}
