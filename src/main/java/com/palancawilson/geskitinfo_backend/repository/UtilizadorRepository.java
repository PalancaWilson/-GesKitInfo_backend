package com.palancawilson.geskitinfo_backend.repository;

import com.palancawilson.geskitinfo_backend.domain.Utilizador;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/** Repositório JPA de Utilizador: consultas de autenticação/registo por email. */
public interface UtilizadorRepository extends JpaRepository<Utilizador, Long> {
    Optional<Utilizador> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
}
