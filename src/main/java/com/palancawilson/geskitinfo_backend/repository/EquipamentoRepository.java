package com.palancawilson.geskitinfo_backend.repository;

import com.palancawilson.geskitinfo_backend.domain.Equipamento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/** Repositório JPA de Equipamento: lookup pelo código de negócio (EQ-xxx). */
public interface EquipamentoRepository extends JpaRepository<Equipamento, Long> {
    Optional<Equipamento> findByCodigoIgnoreCase(String codigo);
    boolean existsByCodigoIgnoreCase(String codigo);
}
