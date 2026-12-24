package com.palancawilson.geskitinfo_backend.controller;

import com.palancawilson.geskitinfo_backend.dto.DevolverRequest;
import com.palancawilson.geskitinfo_backend.dto.LevantarRequest;
import com.palancawilson.geskitinfo_backend.dto.PedidoCreateRequest;
import com.palancawilson.geskitinfo_backend.dto.PedidoResponse;
import com.palancawilson.geskitinfo_backend.dto.ProblemasRequest;
import com.palancawilson.geskitinfo_backend.dto.RepassarRequest;
import com.palancawilson.geskitinfo_backend.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Endpoints de pedidos de empréstimo (F3 + devolução/rePasse). */
@RestController
@RequestMapping("/pedidos")
public class PedidoController {
    private final PedidoService service;

    public PedidoController(PedidoService service) {
        this.service = service;
    }

    @GetMapping
    public List<PedidoResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{codigo}")
    public PedidoResponse obter(@PathVariable String codigo) {
        return service.obterPorCodigo(codigo);
    }

    /** F3.1 - criar pedido. */
    @PostMapping
    public ResponseEntity<PedidoResponse> criar(@Valid @RequestBody PedidoCreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(req));
    }

    /** F3.2 - confirmar levantamento (técnico). */
    @PostMapping("/{codigo}/levantar")
    public PedidoResponse levantar(@PathVariable String codigo, @Valid @RequestBody LevantarRequest req) {
        return service.levantar(codigo, req);
    }

    /** Confirmar devolução (técnico). */
    @PostMapping("/{codigo}/devolver")
    public PedidoResponse devolver(@PathVariable String codigo, @Valid @RequestBody DevolverRequest req) {
        return service.devolver(codigo, req);
    }

    /** Repassar pedido para outro utilizador. */
    @PostMapping("/{codigo}/repassar")
    public PedidoResponse repassar(@PathVariable String codigo, @Valid @RequestBody RepassarRequest req) {
        return service.repassar(codigo, req);
    }
    /** Reportar problemas nos itens do pedido. */
    @PatchMapping("/{codigo}/problemas")
    public PedidoResponse problemas(@PathVariable String codigo, @Valid @RequestBody ProblemasRequest req) {
        return service.registarProblemas(codigo, req);
    }

    /** Cancelar/arquivar pedido. */
    @PostMapping("/{codigo}/cancelar")
    public PedidoResponse cancelar(@PathVariable String codigo) {
        return service.cancelar(codigo);
    }
}