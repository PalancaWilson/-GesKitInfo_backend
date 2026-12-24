package com.palancawilson.geskitinfo_backend.dto;

import com.palancawilson.geskitinfo_backend.domain.PedidoEmprestimo;
import java.time.LocalDateTime;
import java.util.List;

/** Representação de pedido devolvida pela API. */
public record PedidoResponse(Long id, String codigo, String nomeRequerente, String emailRequerente,
                             String departamento, String nomeTecnico, LocalDateTime criadoEm,
                             LocalDateTime prazoDevolucao, String estado, boolean atrasada,
                             LocalDateTime levantadoEm, LocalDateTime devolvidoEm, String recebidoPor,
                             String notaLocal, String codigoRepasse, String nomeDestinoRepasse,
                             String emailDestinoRepasse, LocalDateTime repassadoEm, String modoRepasse,
                             List<ItemPedidoResponse> itens, List<String> eventos) {
    public static PedidoResponse of(PedidoEmprestimo p) {
        return new PedidoResponse(p.getId(), p.getCodigo(), p.getNomeRequerente(), p.getEmailRequerente(),
                p.getDepartamento(), p.getNomeTecnico(), p.getCriadoEm(), p.getPrazoDevolucao(),
                p.getEstado().name(), p.isAtrasada(), p.getLevantadoEm(), p.getDevolvidoEm(), p.getRecebidoPor(),
                p.getNotaLocal(), p.getCodigoRepasse(), p.getNomeDestinoRepasse(), p.getEmailDestinoRepasse(),
                p.getRepassadoEm(), p.getModoRepasse(),
                p.getItens().stream().map(ItemPedidoResponse::of).toList(),
                p.getEventos().stream().map(e -> e.getDescricao()).toList());
    }
}
