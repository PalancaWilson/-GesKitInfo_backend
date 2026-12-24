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
        Local l = repo.findByNomeIgnoreCase(req.nome().trim()).orElseGet(Local::new);
        l.setNome(req.nome().trim());
        l.setTipo(req.tipo().trim());
        l.setDetalhes(req.detalhes());
        l.setCriador(req.criador());
        return LocalResponse.of(repo.save(l));
    }

    @Transactional
    public void apagar(String nome) {
        Local l = repo.findByNomeIgnoreCase(nome)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "E_NAO_ENCONTRADO", "Local não encontrado"));
        repo.delete(l);
    }
}
