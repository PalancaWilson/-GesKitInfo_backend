package com.palancawilson.geskitinfo_backend.repository;

import com.palancawilson.geskitinfo_backend.domain.Notificacao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/** Repositório JPA de Notificacao: listagens ordenadas por data (mais recente primeiro). */
public interface NotificacaoRepository extends JpaRepository<Notificacao, Long> {
    List<Notificacao> findAllByOrderByCriadaEmDesc();
    List<Notificacao> findByUtilizadorIdOrderByCriadaEmDesc(Long utilizadorId);
}
