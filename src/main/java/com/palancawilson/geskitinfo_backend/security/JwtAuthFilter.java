package com.palancawilson.geskitinfo_backend.security;

import com.palancawilson.geskitinfo_backend.repository.SessaoTokenRepository;
import com.palancawilson.geskitinfo_backend.repository.UtilizadorRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Filtro executado uma vez por pedido para autenticar via JWT.
 * Lê o header Authorization: Bearer <token>, valida-o e, se a sessão estiver ativa,
 * coloca o utilizador autenticado no SecurityContext do Spring.
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final SessaoTokenRepository sessaoTokenRepository;
    private final UtilizadorRepository utilizadorRepository;

    public JwtAuthFilter(JwtService jwtService, SessaoTokenRepository sessaoTokenRepository,
                         UtilizadorRepository utilizadorRepository) {
        this.jwtService = jwtService;
        this.sessaoTokenRepository = sessaoTokenRepository;
        this.utilizadorRepository = utilizadorRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        // Só tenta autenticar quando existe um Bearer token.
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            // 1) Valida assinatura/expiração do JWT.
            if (jwtService.valido(token)) {
                // 2) Confirma que a sessão existe na BD e não foi revogada (logout).
                var sessao = sessaoTokenRepository.findByTokenHashAndRevogadoFalse(jwtService.hashToken(token));
                // 3) Confirma que a sessão ainda não expirou no servidor.
                if (sessao.isPresent() && sessao.get().getExpiraEm().isAfter(LocalDateTime.now())) {
                    String email = jwtService.extrairEmail(token);
                    var user = utilizadorRepository.findByEmailIgnoreCase(email);
                    // 4) Só autentica utilizadores ativos e atribui a ROLE com base no papel.
                    if (user.isPresent() && user.get().isAtivo()) {
                        var auth = new UsernamePasswordAuthenticationToken(
                                email, null,
                                List.of(new SimpleGrantedAuthority("ROLE_" + user.get().getPapel().name())));
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    }
                }
            }
        }
        // Segue sempre a cadeia; pedidos sem auth válida continuam sem autenticação.
        chain.doFilter(request, response);
    }
}
