package com.palancawilson.geskitinfo_backend.controller;

import com.palancawilson.geskitinfo_backend.repository.UtilizadorRepository;
import com.palancawilson.geskitinfo_backend.validation.ValidacaoCredenciais;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Verificação de disponibilidade de email para o ecrã de registo. */
@RestController
@RequestMapping("/auth")
public class VerificacaoEmailController {
    private final UtilizadorRepository repo;

    public VerificacaoEmailController(UtilizadorRepository repo) { this.repo = repo; }

    @GetMapping("/exists")
    public Map<String, Boolean> exists(@RequestParam String email) {
        String normalizado = ValidacaoCredenciais.validarEmail(email);
        return Map.of("existe", repo.existsByEmailIgnoreCase(normalizado));
    }
}