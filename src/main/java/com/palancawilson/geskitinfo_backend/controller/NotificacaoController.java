package com.palancawilson.geskitinfo_backend.controller;

import com.palancawilson.geskitinfo_backend.domain.Notificacao;
import com.palancawilson.geskitinfo_backend.domain.Utilizador;
import com.palancawilson.geskitinfo_backend.exception.ApiException;
import com.palancawilson.geskitinfo_backend.dto.ChegadaRequest;
import com.palancawilson.geskitinfo_backend.repository.NotificacaoRepository;
import com.palancawilson.geskitinfo_backend.repository.UtilizadorRepository;
import com.palancawilson.geskitinfo_backend.service.ChegadaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Endpoints de notificações (lista por utilizador autenticado). */
@RestController
@RequestMapping("/notificacoes")
public class NotificacaoController {
    private final NotificacaoRepository notificacaoRepository;
    private final UtilizadorRepository utilizadorRepository;
    private final ChegadaService chegadaService;

    public NotificacaoController(NotificacaoRepository notificacaoRepository, UtilizadorRepository utilizadorRepository,
                                 ChegadaService chegadaService) {
        this.notificacaoRepository = notificacaoRepository;
        this.utilizadorRepository = utilizadorRepository;
        this.chegadaService = chegadaService;
    }

    @GetMapping
    public List<Map<String, Object>> listar() {
        Utilizador u = utilizadorAutenticado();
        return notificacaoRepository.findByUtilizadorIdOrderByCriadaEmDesc(u.getId()).stream()
                .filter(n -> !n.isLida())
                .map(n -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", n.getId());
                    m.put("mensagem", n.getMensagem());
                    m.put("lida", n.isLida());
                    m.put("criadaEm", n.getCriadaEm() != null ? n.getCriadaEm().toString() : null);
                    return m;
                })
                .toList();
    }

    @PostMapping
    public ResponseEntity<Void> criar(@RequestBody Map<String, String> body) {
        Utilizador u = utilizadorAutenticado();
        String mensagem = body.get("mensagem");
        if (mensagem == null || mensagem.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "E_VALIDACAO", "Mensagem obrigatória");
        }
        Notificacao n = new Notificacao();
        n.setUtilizador(u);
        n.setMensagem(mensagem.trim());
        notificacaoRepository.save(n);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    /** Gera lembrete de chegada ao ISPTEC com base nos pedidos pendentes do utilizador. */
    @PostMapping("/chegada")
    public Map<String, String> chegada(@RequestBody(required = false) ChegadaRequest req) {
        return Map.of("mensagem", chegadaService.registarChegada());
    }

    @PatchMapping("/read")
    public ResponseEntity<Void> marcarLidas() {
        Utilizador u = utilizadorAutenticado();
        notificacaoRepository.findByUtilizadorIdOrderByCriadaEmDesc(u.getId()).forEach(n -> { n.setLida(true); notificacaoRepository.save(n); });
        return ResponseEntity.noContent().build();
    }

    private Utilizador utilizadorAutenticado() {
        String email = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return utilizadorRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "E_AUTH", "Sessão inválida"));
    }
}
