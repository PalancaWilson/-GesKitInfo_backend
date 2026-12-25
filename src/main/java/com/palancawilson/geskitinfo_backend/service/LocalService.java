package com.palancawilson.geskitinfo_backend.service;

import com.palancawilson.geskitinfo_backend.domain.Local;
import com.palancawilson.geskitinfo_backend.dto.LocalRequest;
import com.palancawilson.geskitinfo_backend.dto.LocalResponse;
import com.palancawilson.geskitinfo_backend.exception.ApiException;
import com.palancawilson.geskitinfo_backend.repository.LocalRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LocalService {
    private final LocalRepository repo;

    public LocalService(LocalRepository repo) { this.repo = repo; }

    public List<LocalResponse> listar() {
        return repo.findAll().stream().map(LocalResponse::of).toList();
    }

    @Transactional
    public LocalResponse guardar(LocalRequest req) {
        String nome = textoObrigatorio(req.nome(), "Nome é obrigatório", 120);
        String tipo = textoObrigatorio(req.tipo(), "Tipo é obrigatório", 60);
        String detalhes = textoOpcional(req.detalhes(), 500);
        String criador = textoOpcional(req.criador(), 100);
        Local l = repo.findByNomeIgnoreCase(nome).orElseGet(Local::new);
        l.setNome(nome);
        l.setTipo(tipo);
        l.setDetalhes(detalhes);
        l.setCriador(criador);
        return LocalResponse.of(repo.save(l));
    }

    @Transactional
    public void apagar(String nome) {
        String nomeLimpo = textoObrigatorio(nome, "Nome é obrigatório", 120);
        Local l = repo.findByNomeIgnoreCase(nomeLimpo)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "E_NAO_ENCONTRADO", "Local não encontrado"));
        repo.delete(l);
    }

    private String textoObrigatorio(String valor, String mensagem, int max) {
        String v = valor == null ? "" : valor.trim();
        if (v.isEmpty()) throw new ApiException(HttpStatus.BAD_REQUEST, "E_VALIDACAO", mensagem);
        if (v.length() > max) throw new ApiException(HttpStatus.BAD_REQUEST, "E_VALIDACAO", mensagem);
        return v;
    }

    private String textoOpcional(String valor, int max) {
        if (valor == null) return null;
        String v = valor.trim();
        if (v.length() > max) throw new ApiException(HttpStatus.BAD_REQUEST, "E_VALIDACAO", "Campo excede o tamanho máximo");
        return v.isEmpty() ? null : v;
    }
}