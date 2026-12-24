package com.palancawilson.geskitinfo_backend.controller;

import com.palancawilson.geskitinfo_backend.dto.PasswordUpdateRequest;
import com.palancawilson.geskitinfo_backend.dto.PerfilUpdateRequest;
import com.palancawilson.geskitinfo_backend.dto.UtilizadorResponse;
import com.palancawilson.geskitinfo_backend.service.PerfilService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Perfil e palavra-passe do utilizador autenticado. */
@RestController
@RequestMapping("/utilizadores")
public class PerfilController {
    private final PerfilService service;

    public PerfilController(PerfilService service) { this.service = service; }

    /** Actualiza nome e departamento do utilizador autenticado. */
    @PatchMapping("/me")
    public UtilizadorResponse atualizarPerfil(@Valid @RequestBody PerfilUpdateRequest req) {
        return service.atualizarPerfil(req);
    }

    /** Altera a palavra-passe e revoga as sessões activas. */
    @PatchMapping("/me/password")
    public ResponseEntity<Void> alterarPalavraPasse(@Valid @RequestBody PasswordUpdateRequest req) {
        service.alterarPalavraPasse(req);
        return ResponseEntity.noContent().build();
    }
}
