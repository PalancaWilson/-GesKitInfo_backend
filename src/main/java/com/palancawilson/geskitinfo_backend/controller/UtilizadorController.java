package com.palancawilson.geskitinfo_backend.controller;

import com.palancawilson.geskitinfo_backend.dto.UtilizadorResponse;
import com.palancawilson.geskitinfo_backend.repository.UtilizadorRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Lista pública de utilizadores autenticados (sem palavras-passe). */
@RestController
@RequestMapping("/utilizadores")
public class UtilizadorController {
    private final UtilizadorRepository repo;

    public UtilizadorController(UtilizadorRepository repo) { this.repo = repo; }

    @GetMapping
    public List<UtilizadorResponse> listar() {
        return repo.findAll().stream().map(UtilizadorResponse::of).toList();
    }
}
