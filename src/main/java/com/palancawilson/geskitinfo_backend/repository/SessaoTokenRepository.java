package com.palancawilson.geskitinfo_backend.repository;

import com.palancawilson.geskitinfo_backend.domain.SessaoToken;
import com.palancawilson.geskitinfo_backend.domain.Utilizador;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

/** Repositório JPA de SessaoToken: valida se um token (pelo hash) ainda está ativo. */
public interface SessaoTokenRepository extends JpaRepository<SessaoToken, Long> {
    Optional<SessaoToken> findByTokenHashAndRevogadoFalse(String tokenHash);
    List<SessaoToken> findByUtilizadorAndRevogadoFalse(Utilizador utilizador);
}
