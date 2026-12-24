package com.palancawilson.geskitinfo_backend.service;

import com.palancawilson.geskitinfo_backend.domain.*;
import com.palancawilson.geskitinfo_backend.dto.DevolverRequest;
import com.palancawilson.geskitinfo_backend.dto.LevantarRequest;
import com.palancawilson.geskitinfo_backend.dto.PedidoCreateRequest;
import com.palancawilson.geskitinfo_backend.dto.PedidoResponse;
import com.palancawilson.geskitinfo_backend.dto.RepassarRequest;
import com.palancawilson.geskitinfo_backend.exception.ApiException;
import com.palancawilson.geskitinfo_backend.repository.EquipamentoRepository;
import com.palancawilson.geskitinfo_backend.repository.PedidoEmprestimoRepository;
import com.palancawilson.geskitinfo_backend.repository.UtilizadorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/** Serviço de pedidos de empréstimo (F3: criar, levantar, devolver, repassar). */
@Service
public class PedidoService {
    private final PedidoEmprestimoRepository pedidoRepository;
    private final EquipamentoRepository equipamentoRepository;
    private final UtilizadorRepository utilizadorRepository;

    public PedidoService(PedidoEmprestimoRepository pedidoRepository, EquipamentoRepository equipamentoRepository,
                         UtilizadorRepository utilizadorRepository) {
        this.pedidoRepository = pedidoRepository;
        this.equipamentoRepository = equipamentoRepository;
        this.utilizadorRepository = utilizadorRepository;
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listar() {
        return pedidoRepository.findAll().stream().map(PedidoResponse::of).toList();
    }

    @Transactional(readOnly = true)
    public PedidoResponse obterPorCodigo(String codigo) {
        return PedidoResponse.of(buscarPedido(codigo));
    }

    /** F3.1: cria pedido (estado PENDENTE) e associa itens de forma atómica. */
    @Transactional
    public PedidoResponse criar(PedidoCreateRequest req) {
        Utilizador requerente = utilizadorAutenticado();
        if (req.dataPrevista().isBefore(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "E_VALIDACAO", "dataPrevista inválida");
        }

        PedidoEmprestimo p = new PedidoEmprestimo();
        p.setCodigo(gerarCodigoPedido());
        p.setNomeRequerente(requerente.getNome());
        p.setEmailRequerente(requerente.getEmail());
        p.setDepartamento(requerente.getDepartamento());
        p.setCriadoEm(LocalDateTime.now());
        p.setPrazoDevolucao(req.dataPrevista());
        p.setEstado(PedidoEmprestimo.Estado.PENDENTE);
        p.setNotaLocal("DTI/ISPTEC");

        for (String cod : req.listaEquipamentos()) {
            Equipamento eq = equipamentoRepository.findByCodigoIgnoreCase(cod.trim())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "E_NAO_ENCONTRADO", "Equipamento não encontrado: " + cod));
            // Verifica disponibilidade: não pode estar num pedido ativo (PENDENTE/REPASSADO).
            boolean indisponivel = pedidoRepository.findAll().stream()
                    .filter(x -> x.getEstado() == PedidoEmprestimo.Estado.PENDENTE || x.getEstado() == PedidoEmprestimo.Estado.REPASSADO)
                    .flatMap(x -> x.getItens().stream())
                    .anyMatch(i -> i.getEquipamento().getId().equals(eq.getId()));
            if (indisponivel || (eq.getQuantidade() != null && eq.getQuantidade() <= 0)) {
                throw new ApiException(HttpStatus.CONFLICT, "E_INDISPONIVEL", "Equipamento indisponível: " + cod);
            }
            ItemPedido item = new ItemPedido();
            item.setPedido(p);
            item.setEquipamento(eq);
            p.getItens().add(item);
        }

        p.adicionarEvento("Pedido registado por " + requerente.getNome());
        return PedidoResponse.of(pedidoRepository.save(p));
    }

    /** F3.2: confirma levantamento (apenas TECNICO), valida dono e estado. */
    @Transactional
    public PedidoResponse levantar(String codigo, LevantarRequest req) {
        Utilizador tecnico = utilizadorAutenticado();
        if (tecnico.getPapel() != Utilizador.Papel.TECNICO) {
            throw new ApiException(HttpStatus.FORBIDDEN, "E_PERMISSAO", "Apenas técnicos podem confirmar levantamento");
        }
        PedidoEmprestimo p = buscarPedido(codigo);
        if (p.getEstado() != PedidoEmprestimo.Estado.PENDENTE || p.getLevantadoEm() != null) {
            throw new ApiException(HttpStatus.CONFLICT, "E_ESTADO_INVALIDO", "Pedido não está disponível para levantamento");
        }
        Utilizador dono = utilizadorRepository.findById(req.userId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "E_NAO_ENCONTRADO", "Utilizador não encontrado"));
        if (!p.getEmailRequerente().equalsIgnoreCase(dono.getEmail())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "E_PERMISSAO", "Utilizador não corresponde ao dono do pedido");
        }
        p.setLevantadoEm(LocalDateTime.now());
        p.adicionarEvento("Levantamento confirmado por " + dono.getNome() + " (técnico: " + tecnico.getNome() + ")");
        return PedidoResponse.of(pedidoRepository.save(p));
    }

    /** Marca devolução do pedido (técnico). */
    @Transactional
    public PedidoResponse devolver(String codigo, DevolverRequest req) {
        Utilizador tecnico = utilizadorAutenticado();
        if (tecnico.getPapel() != Utilizador.Papel.TECNICO) {
            throw new ApiException(HttpStatus.FORBIDDEN, "E_PERMISSAO", "Apenas técnicos podem confirmar devolução");
        }
        PedidoEmprestimo p = buscarPedido(codigo);
        if (p.getEstado() != PedidoEmprestimo.Estado.PENDENTE && p.getEstado() != PedidoEmprestimo.Estado.REPASSADO) {
            throw new ApiException(HttpStatus.CONFLICT, "E_ESTADO_INVALIDO", "Pedido não está ativo");
        }
        p.setEstado(PedidoEmprestimo.Estado.DEVOLVIDO);
        p.setDevolvidoEm(LocalDateTime.now());
        p.setRecebidoPor(req.recebidoPor().trim());
        p.adicionarEvento("Devolução confirmada. Recebido por " + req.recebidoPor().trim());
        return PedidoResponse.of(pedidoRepository.save(p));
    }

    /** Repassa o pedido para outro utilizador (dono atual). */
    @Transactional
    public PedidoResponse repassar(String codigo, RepassarRequest req) {
        Utilizador atual = utilizadorAutenticado();
        PedidoEmprestimo p = buscarPedido(codigo);
        if (p.getEstado() != PedidoEmprestimo.Estado.PENDENTE && p.getEstado() != PedidoEmprestimo.Estado.REPASSADO) {
            throw new ApiException(HttpStatus.CONFLICT, "E_ESTADO_INVALIDO", "Pedido não está ativo para repasse");
        }
        String emailDono = p.getEmailDestinoRepasse() != null ? p.getEmailDestinoRepasse() : p.getEmailRequerente();
        if (!emailDono.equalsIgnoreCase(atual.getEmail())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "E_PERMISSAO", "Apenas o responsável atual pode repassar");
        }
        p.setEstado(PedidoEmprestimo.Estado.REPASSADO);
        p.setCodigoRepasse(gerarCodigoRepasse());
        p.setNomeDestinoRepasse(req.nomeDestino().trim());
        p.setEmailDestinoRepasse(req.emailDestino().trim().toLowerCase());
        p.setRepassadoEm(LocalDateTime.now());
        p.setModoRepasse(req.modo().trim().toUpperCase());
        p.adicionarEvento("Repassado para " + p.getNomeDestinoRepasse() + " (" + p.getModoRepasse() + ")");
        return PedidoResponse.of(pedidoRepository.save(p));
    }

    /** Regista problemas nos itens de um pedido. */
    @Transactional
    public PedidoResponse registarProblemas(String codigo, com.palancawilson.geskitinfo_backend.dto.ProblemasRequest req) {
        Utilizador autor = utilizadorAutenticado();
        PedidoEmprestimo p = buscarPedido(codigo);
        for (com.palancawilson.geskitinfo_backend.dto.ProblemasRequest.ItemProblema ip : req.itens()) {
            Equipamento eq = equipamentoRepository.findByCodigoIgnoreCase(ip.codigoEquipamento())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "E_NAO_ENCONTRADO", "Equipamento não encontrado"));
            for (ItemPedido item : p.getItens()) {
                if (item.getEquipamento().getId().equals(eq.getId())) {
                    item.setTipoProblema(ip.tipoProblema());
                    item.setDescricaoProblema(ip.descricaoProblema());
                }
            }
        }
        p.adicionarEvento("Problema reportado por " + autor.getNome() + " no pedido " + codigo);
        return PedidoResponse.of(pedidoRepository.save(p));
    }

    /** Cancela/arquiva um pedido pendente. */
    @Transactional
    public PedidoResponse cancelar(String codigo) {
        Utilizador autor = utilizadorAutenticado();
        PedidoEmprestimo p = buscarPedido(codigo);
        if (p.getEstado() != PedidoEmprestimo.Estado.PENDENTE && p.getEstado() != PedidoEmprestimo.Estado.REPASSADO) {
            throw new ApiException(HttpStatus.CONFLICT, "E_ESTADO_INVALIDO", "Pedido não pode ser cancelado");
        }
        p.setEstado(PedidoEmprestimo.Estado.ARQUIVADO);
        p.adicionarEvento("Pedido cancelado por " + autor.getNome());
        return PedidoResponse.of(pedidoRepository.save(p));
    }

    private PedidoEmprestimo buscarPedido(String codigo) {
        return pedidoRepository.findByCodigoIgnoreCase(codigo)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "E_NAO_ENCONTRADO", "Pedido não encontrado"));
    }

    private Utilizador utilizadorAutenticado() {
        String email = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return utilizadorRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "E_AUTH", "Sessão inválida"));
    }

    private String gerarCodigoPedido() {
        int n = (int) pedidoRepository.count() + 1;
        String codigo;
        do { codigo = String.format("PED-2026-%03d", n++); }
        while (pedidoRepository.findByCodigoIgnoreCase(codigo).isPresent());
        return codigo;
    }

    private String gerarCodigoRepasse() {
        int n = (int) pedidoRepository.count() + 1;
        String codigo;
        do { codigo = String.format("REP-2026-%03d", n++); }
        while (pedidoRepository.findByCodigoRepasseIgnoreCase(codigo).isPresent());
        return codigo;
    }
}
