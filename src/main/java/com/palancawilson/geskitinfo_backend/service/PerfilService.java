package com.palancawilson.geskitinfo_backend.service;

import com.palancawilson.geskitinfo_backend.domain.Utilizador;
import com.palancawilson.geskitinfo_backend.dto.PasswordUpdateRequest;
import com.palancawilson.geskitinfo_backend.dto.PerfilUpdateRequest;
import com.palancawilson.geskitinfo_backend.dto.UtilizadorResponse;
import com.palancawilson.geskitinfo_backend.exception.ApiException;
import com.palancawilson.geskitinfo_backend.repository.SessaoTokenRepository;
import com.palancawilson.geskitinfo_backend.repository.UtilizadorRepository;
import com.palancawilson.geskitinfo_backend.validation.ValidacaoCredenciais;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Gestão do perfil e da palavra-passe do utilizador autenticado. */
@Service
public class PerfilService {

    private final UtilizadorRepository utilizadorRepository;
    private final SessaoTokenRepository sessaoTokenRepository;
    private final PasswordEncoder passwordEncoder;

    public PerfilService(UtilizadorRepository utilizadorRepository,
                         SessaoTokenRepository sessaoTokenRepository,
                         PasswordEncoder passwordEncoder) {
        this.utilizadorRepository = utilizadorRepository;
        this.sessaoTokenRepository = sessaoTokenRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UtilizadorResponse atualizarPerfil(PerfilUpdateRequest req) {
        Utilizador u = utilizadorAutenticado();
        String nome = req.nome() == null ? "" : req.nome().trim();
        String departamento = req.departamento() == null ? "" : req.departamento().trim();
        if (nome.length() < 2 || nome.length() > 100) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "E_VALIDACAO", "Nome deve ter entre 2 e 100 caracteres");
        }
        if (departamento.length() < 2 || departamento.length() > 100) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "E_VALIDACAO", "Departamento deve ter entre 2 e 100 caracteres");
        }
        u.setNome(nome);
        u.setDepartamento(departamento);
        return UtilizadorResponse.of(utilizadorRepository.save(u));
    }

    @Transactional
    public void alterarPalavraPasse(PasswordUpdateRequest req) {
        Utilizador u = utilizadorAutenticado();
        if (!passwordEncoder.matches(req.palavraPasseAtual(), u.getPalavraPasseHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "E_AUTH", "Palavra-passe atual incorreta");
        }
        String nova = ValidacaoCredenciais.validarSenhaForte(req.novaPalavraPasse());
        u.setPalavraPasseHash(passwordEncoder.encode(nova));
        utilizadorRepository.save(u);
        sessaoTokenRepository.findByUtilizadorAndRevogadoFalse(u).forEach(s -> {
            s.setRevogado(true);
            sessaoTokenRepository.save(s);
        });
    }

    public Utilizador utilizadorAutenticado() {
        String email = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return utilizadorRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "E_AUTH", "Sessão inválida"));
    }
}