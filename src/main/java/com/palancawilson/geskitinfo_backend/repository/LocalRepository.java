package com.palancawilson.geskitinfo_backend.repository;

import com.palancawilson.geskitinfo_backend.domain.Local;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/** Repositório JPA de Local: lookup pelo nome único. */
public interface LocalRepository extends JpaRepository<Local, Long> {
    Optional<Local> findByNomeIgnoreCase(String nome);
}
