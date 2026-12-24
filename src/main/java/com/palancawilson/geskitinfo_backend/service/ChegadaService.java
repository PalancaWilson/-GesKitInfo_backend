package com.palancawilson.geskitinfo_backend.service;

import com.palancawilson.geskitinfo_backend.domain.Notificacao;
import com.palancawilson.geskitinfo_backend.domain.PedidoEmprestimo;
import com.palancawilson.geskitinfo_backend.domain.Utilizador;
import com.palancawilson.geskitinfo_backend.repository.NotificacaoRepository;
import com.palancawilson.geskitinfo_backend.repository.PedidoEmprestimoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Geração de lembretes de chegada ao ISPTEC com base nos pedidos do utilizador. */
@Service
public class ChegadaService {

    private final PedidoEmprestimoRepository pedidoRepository;
    private final NotificacaoRepository notificacaoRepository;
    private final PerfilService perfilService;

    public ChegadaService(PedidoEmprestimoRepository pedidoRepository,
                          NotificacaoRepository notificacaoRepository,
                          PerfilService perfilService) {
        this.pedidoRepository = pedidoRepository;
        this.notificacaoRepository = notificacaoRepository;
        this.perfilService = perfilService;
    }

    @Transactional
    public String registarChegada() {
        Utilizador u = perfilService.utilizadorAutenticado();
        PedidoEmprestimo alvo = null;
        for (PedidoEmprestimo p : pedidoRepository
                .findByEmailRequerenteIgnoreCaseOrEmailDestinoRepasseIgnoreCase(u.getEmail(), u.getEmail())) {
            if (p.getEstado() == PedidoEmprestimo.Estado.PENDENTE
                    || p.getEstado() == PedidoEmprestimo.Estado.REPASSADO) {
                alvo = p;
                break;
            }
        }
        String mensagem;
        if (alvo == null) {
            mensagem = "Encontra-se no ISPTEC. Não tem equipamentos por devolver.";
        } else if (alvo.getPrazoDevolucao() != null) {
            mensagem = "Encontra-se no ISPTEC: devolva " + alvo.getCodigo() + " no DTI até "
                    + alvo.getPrazoDevolucao().toString() + ".";
        } else {
            mensagem = "Encontra-se no ISPTEC: devolva " + alvo.getCodigo() + " no DTI.";
        }
        Notificacao n = new Notificacao();
        n.setUtilizador(u);
        n.setMensagem(mensagem);
        notificacaoRepository.save(n);
        return mensagem;
    }
}
