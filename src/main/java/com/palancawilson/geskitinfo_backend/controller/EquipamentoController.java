package com.palancawilson.geskitinfo_backend.controller;

import com.palancawilson.geskitinfo_backend.dto.EquipamentoRequest;
import com.palancawilson.geskitinfo_backend.dto.EquipamentoResponse;
import com.palancawilson.geskitinfo_backend.service.EquipamentoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Endpoints de equipamentos (listar/criar/consultar). */
@RestController
@RequestMapping("/equipamentos")
public class EquipamentoController {
    private final EquipamentoService service;

    public EquipamentoController(EquipamentoService service) {
        this.service = service;
    }

    @GetMapping
    public List<EquipamentoResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{codigo}")
    public EquipamentoResponse obter(@PathVariable String codigo) {
        return service.obterPorCodigo(codigo);
    }

    @PostMapping
    public ResponseEntity<EquipamentoResponse> criar(@Valid @RequestBody EquipamentoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(req));
    }
}
