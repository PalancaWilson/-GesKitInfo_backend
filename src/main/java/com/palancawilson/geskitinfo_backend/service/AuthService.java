package com.palancawilson.geskitinfo_backend.service;

import com.palancawilson.geskitinfo_backend.domain.SessaoToken;
import com.palancawilson.geskitinfo_backend.domain.Utilizador;
import com.palancawilson.geskitinfo_backend.dto.AuthResponse;
import com.palancawilson.geskitinfo_backend.dto.LoginRequest;
import com.palancawilson.geskitinfo_backend.dto.RegisterRequest;
import com.palancawilson.geskitinfo_backend.dto.RegisterResponse;
import com.palancawilson.geskitinfo_backend.exception.ApiException;
import com.palancawilson.geskitinfo_backend.repository.SessaoTokenRepository;
import com.palancawilson.geskitinfo_backend.repository.UtilizadorRepository;
import com.palancawilson.geskitinfo_backend.security.JwtService;
import com.palancawilson.geskitinfo_backend.validation.ValidacaoCredenciais;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/** Lógica de autenticação: registo (F1), login/logout (F2). */
@Service
public class AuthService {

    private final UtilizadorRepository utilizadorRepository;
    private final SessaoTokenRepository sessaoTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UtilizadorRepository utilizadorRepository, SessaoTokenRepository sessaoTokenRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.utilizadorRepository = utilizadorRepository;
        this.sessaoTokenRepository = sessaoTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /** F1: regista utilizador (hash da senha). Não cria sessão. */
    @Transactional
    public RegisterResponse registar(RegisterRequest req) {
        String email = ValidacaoCredenciais.validarEmail(req.email());
        String senha = ValidacaoCredenciais.validarSenhaForte(req.palavraPasse());
        if (utilizadorRepository.existsByEmailIgnoreCase(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "E_DUPLICADO", "Email já registado");
        }
        Utilizador u = new Utilizador();
        u.setNome(req.nome().trim());
        u.setEmail(email);
        u.setDepartamento(req.departamento().trim());
        u.setPapel(Utilizador.Papel.SOLICITANTE);
        u.setPalavraPasseHash(passwordEncoder.encode(senha));
        u.setAtivo(true);
        u = utilizadorRepository.save(u);
        return new RegisterResponse(u.getId(), u.getNome(), u.getEmail(), u.getDepartamento(), u.getPapel().name());
    }

    /** F2: autentica e cria sessão/token com expiração. */
    @Transactional
    public AuthResponse login(LoginRequest req) {
        String email = ValidacaoCredenciais.validarEmail(req.email());
        Utilizador u = utilizadorRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "E_AUTH", "Credenciais inválidas"));
        // Não revelar se o email existe: mesma mensagem para email/senha inválidos.
        if (!u.isAtivo() || !passwordEncoder.matches(req.palavraPasse(), u.getPalavraPasseHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "E_AUTH", "Credenciais inválidas");
        }
        String token = jwtService.gerarToken(u.getEmail(), u.getPapel().name());
        LocalDateTime expiraEm = LocalDateTime.now().plusSeconds(jwtService.getExpirationMs() / 1000);

        // Persiste o hash do token para permitir revogação no logout.
        SessaoToken sessao = new SessaoToken();
        sessao.setUtilizador(u);
        sessao.setTokenHash(jwtService.hashToken(token));
        sessao.setExpiraEm(expiraEm);
        sessao.setRevogado(false);
        sessaoTokenRepository.save(sessao);

        return new AuthResponse(token, expiraEm.toString(), u.getId(), u.getNome(), u.getEmail(),
                u.getDepartamento(), u.getPapel().name());
    }

    /** F2: invalida a sessão (logout). Idempotente no efeito: sessão deixa de ser válida. */
    @Transactional
    public void logout(String authorizationHeader) {
        String token = extrairToken(authorizationHeader);
        SessaoToken sessao = sessaoTokenRepository.findByTokenHashAndRevogadoFalse(jwtService.hashToken(token))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "E_AUTH", "Sessão inválida"));
        sessao.setRevogado(true);
        sessaoTokenRepository.save(sessao);
    }

    private String extrairToken(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "E_AUTH", "Token em falta");
        }
        return authorizationHeader.substring(7);
    }
}
