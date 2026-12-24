package com.palancawilson.geskitinfo_backend.controller;

import com.palancawilson.geskitinfo_backend.dto.LocalRequest;
import com.palancawilson.geskitinfo_backend.dto.LocalResponse;
import com.palancawilson.geskitinfo_backend.service.LocalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/locais")
public class LocalController {
    private final LocalService service;

    public LocalController(LocalService service) { this.service = service; }

    @GetMapping
    public List<LocalResponse> listar() { return service.listar(); }

    @PostMapping
    public ResponseEntity<LocalResponse> criar(@Valid @RequestBody LocalRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.guardar(req));
    }

    @PutMapping("/{nome}")
    public LocalResponse atualizar(@PathVariable String nome, @Valid @RequestBody LocalRequest req) {
        return service.guardar(new LocalRequest(nome, req.tipo(), req.detalhes(), req.criador()));
    }

    @DeleteMapping("/{nome}")
    public ResponseEntity<Void> apagar(@PathVariable String nome) {
        service.apagar(nome);
        return ResponseEntity.noContent().build();
    }
}
