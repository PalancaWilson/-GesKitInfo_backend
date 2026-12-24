package com.palancawilson.geskitinfo_backend.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Date;

/**
 * Serviço responsável por gerar, validar e interpretar tokens JWT.
 * O token identifica o utilizador autenticado (F2 - login/logout do protocolo).
 */
@Service
public class JwtService {

    // Chave secreta HMAC usada para assinar/verificar o JWT (vem de app.jwt.secret).
    private final SecretKey key;
    // Tempo de vida do token em milissegundos (vem de app.jwt.expiration-ms).
    private final long expirationMs;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-ms}") long expirationMs) {
        // Constrói a chave HMAC a partir do segredo configurado.
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    /** Gera um JWT assinado contendo o email (subject) e o papel do utilizador. */
    public String gerarToken(String email, String papel) {
        Date agora = new Date();
        Date expira = new Date(agora.getTime() + expirationMs);
        return Jwts.builder()
                .subject(email)
                .claim("papel", papel)
                .issuedAt(agora)
                .expiration(expira)
                .signWith(key)
                .compact();
    }

    /** Extrai o email (subject) de um token já assinado. */
    public String extrairEmail(String token) {
        return Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token).getPayload().getSubject();
    }

    /** Valida assinatura e expiração do token; devolve false se for inválido/expirado. */
    public boolean valido(String token) {
        try {
            Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public long getExpirationMs() {
        return expirationMs;
    }

    /**
     * Calcula o hash SHA-256 do token para armazenamento seguro na BD (tabela sessoes_token).
     * Nunca se persiste o token em claro; guarda-se apenas o hash para revogação/validação.
     */
    public String hashToken(String token) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] d = md.digest(token.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
