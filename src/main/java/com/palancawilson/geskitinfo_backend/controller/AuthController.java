package com.palancawilson.geskitinfo_backend.controller;

import com.palancawilson.geskitinfo_backend.dto.AuthResponse;
import com.palancawilson.geskitinfo_backend.dto.ForgotPasswordRequest;
import com.palancawilson.geskitinfo_backend.dto.GoogleLoginRequest;
import com.palancawilson.geskitinfo_backend.dto.LoginRequest;
import com.palancawilson.geskitinfo_backend.dto.RegisterRequest;
import com.palancawilson.geskitinfo_backend.dto.RegisterResponse;
import com.palancawilson.geskitinfo_backend.dto.ResetPasswordRequest;
import com.palancawilson.geskitinfo_backend.exception.ApiException;
import com.palancawilson.geskitinfo_backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** Endpoints de autenticação (F1 registo, F2 login/logout). */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** Regista um novo utilizador. */
    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registar(request));
    }

    /** Autentica e devolve um token de sessão. */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    /** Invalida a sessão associada ao token Bearer. */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        authService.logout(authorization);
        return ResponseEntity.ok(Map.of("ok", true));
    }

    /** Preparado: autenticação Google (desativada até configurar GOOGLE_CLIENT_ID). */
    @PostMapping("/google")
    public ResponseEntity<AuthResponse> google(@Valid @RequestBody GoogleLoginRequest request) {
        throw naoConfigurado();
    }

    /** Preparado: pedido de recuperação de palavra-passe (desativado até configurar SMTP). */
    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, Object>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        throw naoConfigurado();
    }

    /** Preparado: redefinição com token (desativado até configurar SMTP). */
    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, Object>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        throw naoConfigurado();
    }

    private ApiException naoConfigurado() {
        return new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "E_CONFIGURACAO",
                "Funcionalidade pendente de configuração pelo DTI.");
    }
}
