package com.palancawilson.geskitinfo_backend.repository;

import com.palancawilson.geskitinfo_backend.domain.PedidoEmprestimo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

/** Repositório JPA de PedidoEmprestimo: busca por código, repasse e por responsável. */
public interface PedidoEmprestimoRepository extends JpaRepository<PedidoEmprestimo, Long> {
    Optional<PedidoEmprestimo> findByCodigoIgnoreCase(String codigo);
    Optional<PedidoEmprestimo> findByCodigoRepasseIgnoreCase(String codigoRepasse);
    // Lista pedidos em que o utilizador é requerente ou destinatário de repasse.
    List<PedidoEmprestimo> findByEmailRequerenteIgnoreCaseOrEmailDestinoRepasseIgnoreCase(String email, String email2);
}
