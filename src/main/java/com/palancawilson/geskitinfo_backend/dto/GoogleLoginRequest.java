package com.palancawilson.geskitinfo_backend.dto;

import jakarta.validation.constraints.NotBlank;

/** Autenticação com Google ID token (preparado, desativado sem GOOGLE_CLIENT_ID). */
public record GoogleLoginRequest(@NotBlank(message = "ID token obrigatório") String idToken) {}
