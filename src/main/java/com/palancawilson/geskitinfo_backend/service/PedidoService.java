package com.palancawilson.geskitinfo_backend.service;

import com.palancawilson.geskitinfo_backend.domain.*;
import com.palancawilson.geskitinfo_backend.dto.DevolverRequest;
import com.palancawilson.geskitinfo_backend.dto.LevantarRequest;
import com.palancawilson.geskitinfo_backend.dto.PedidoCreateRequest;
import com.palancawilson.geskitinfo_backend.dto.PedidoResponse;
import com.palancawilson.geskitinfo_backend.dto.ProblemasRequest;
import com.palancawilson.geskitinfo_backend.dto.RepassarRequest;
import com.palancawilson.geskitinfo_backend.exception.ApiException;
import com.palancawilson.geskitinfo_backend.repository.EquipamentoRepository;
import com.palancawilson.geskitinfo_backend.repository.PedidoEmprestimoRepository;
import com.palancawilson.geskitinfo_backend.repository.UtilizadorRepository;
import com.palancawilson.geskitinfo_backend.validation.ValidacaoCredenciais;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Serviço de pedidos de empréstimo (F3: criar, levantar, devolver, repassar). */
@Service
public class PedidoService {
    private static final Set<String> MODOS_REPASSE = Set.of("ONLINE", "OFFLINE");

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
        if (req.dataPrevista() == null || !req.dataPrevista().isAfter(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "E_VALIDACAO", "Data prevista deve ser futura");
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

        Set<String> codigos = new LinkedHashSet<>();
        for (String cod : req.listaEquipamentos()) {
            String codigoEquipamento = textoObrigatorio(cod, "Código de equipamento inválido", 30);
            if (!codigos.add(codigoEquipamento.toUpperCase(Locale.ROOT))) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "E_VALIDACAO", "Lista de equipamentos contém duplicados");
            }
            Equipamento eq = equipamentoRepository.findByCodigoIgnoreCase(codigoEquipamento)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "E_NAO_ENCONTRADO", "Equipamento não encontrado: " + codigoEquipamento));
            // Verifica disponibilidade: não pode estar num pedido ativo (PENDENTE/REPASSADO).
            boolean indisponivel = pedidoRepository.findAll().stream()
                    .filter(x -> x.getEstado() == PedidoEmprestimo.Estado.PENDENTE || x.getEstado() == PedidoEmprestimo.Estado.REPASSADO)
                    .flatMap(x -> x.getItens().stream())
                    .anyMatch(i -> i.getEquipamento().getId().equals(eq.getId()));
            if (indisponivel || (eq.getQuantidade() != null && eq.getQuantidade() <= 0)) {
                throw new ApiException(HttpStatus.CONFLICT, "E_INDISPONIVEL", "Equipamento indisponível: " + codigoEquipamento);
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
        if (req.userId() == null || req.userId() <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "E_VALIDACAO", "userId inválido");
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
        String recebidoPor = textoObrigatorio(req.recebidoPor(), "Recebido por é obrigatório", 100);
        p.setEstado(PedidoEmprestimo.Estado.DEVOLVIDO);
        p.setDevolvidoEm(LocalDateTime.now());
        p.setRecebidoPor(recebidoPor);
        p.adicionarEvento("Devolução confirmada. Recebido por " + recebidoPor);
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
        String nomeDestino = textoObrigatorio(req.nomeDestino(), "Nome do destino é obrigatório", 100);
        String emailDestino = ValidacaoCredenciais.validarEmail(req.emailDestino());
        String modo = textoObrigatorio(req.modo(), "Modo é obrigatório", 20).toUpperCase(Locale.ROOT);
        if (!MODOS_REPASSE.contains(modo)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "E_VALIDACAO", "Modo deve ser ONLINE ou OFFLINE");
        }
        if (emailDestino.equalsIgnoreCase(atual.getEmail())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "E_VALIDACAO", "Não é possível repassar para si próprio");
        }
        p.setEstado(PedidoEmprestimo.Estado.REPASSADO);
        p.setCodigoRepasse(gerarCodigoRepasse());
        p.setNomeDestinoRepasse(nomeDestino);
        p.setEmailDestinoRepasse(emailDestino);
        p.setRepassadoEm(LocalDateTime.now());
        p.setModoRepasse(modo);
        p.adicionarEvento("Repassado para " + p.getNomeDestinoRepasse() + " (" + p.getModoRepasse() + ")");
        return PedidoResponse.of(pedidoRepository.save(p));
    }

    /** Regista problemas nos itens de um pedido. */
    @Transactional
    public PedidoResponse registarProblemas(String codigo, ProblemasRequest req) {
        Utilizador autor = utilizadorAutenticado();
        PedidoEmprestimo p = buscarPedido(codigo);
        if (req.itens() == null || req.itens().isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "E_VALIDACAO", "Lista de itens é obrigatória");
        }
        for (ProblemasRequest.ItemProblema ip : req.itens()) {
            String codigoEquipamento = textoObrigatorio(ip.codigoEquipamento(), "Código do equipamento é obrigatório", 30);
            String tipoProblema = textoObrigatorio(ip.tipoProblema(), "Tipo de problema é obrigatório", 60);
            String descricao = ip.descricaoProblema() == null ? null : ip.descricaoProblema().trim();
            if (descricao != null && descricao.length() > 500) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "E_VALIDACAO", "Descrição deve ter no máximo 500 caracteres");
            }
            Equipamento eq = equipamentoRepository.findByCodigoIgnoreCase(codigoEquipamento)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "E_NAO_ENCONTRADO", "Equipamento não encontrado"));
            boolean pertence = false;
            for (ItemPedido item : p.getItens()) {
                if (item.getEquipamento().getId().equals(eq.getId())) {
                    item.setTipoProblema(tipoProblema);
                    item.setDescricaoProblema(descricao == null || descricao.isEmpty() ? null : descricao);
                    pertence = true;
                }
            }
            if (!pertence) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "E_VALIDACAO", "Equipamento não pertence ao pedido: " + codigoEquipamento);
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
        String codigoLimpo = textoObrigatorio(codigo, "Código do pedido é obrigatório", 40);
        return pedidoRepository.findByCodigoIgnoreCase(codigoLimpo)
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

    private String textoObrigatorio(String valor, String mensagem, int max) {
        String v = valor == null ? "" : valor.trim();
        if (v.isEmpty() || v.length() > max) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "E_VALIDACAO", mensagem);
        }
        return v;
    }
}