package com.palancawilson.geskitinfo_backend.service;

import com.palancawilson.geskitinfo_backend.domain.Equipamento;
import com.palancawilson.geskitinfo_backend.dto.EquipamentoRequest;
import com.palancawilson.geskitinfo_backend.dto.EquipamentoResponse;
import com.palancawilson.geskitinfo_backend.exception.ApiException;
import com.palancawilson.geskitinfo_backend.repository.EquipamentoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Serviço de gestão de equipamentos. */
@Service
public class EquipamentoService {
    private final EquipamentoRepository equipamentoRepository;

    public EquipamentoService(EquipamentoRepository equipamentoRepository) {
        this.equipamentoRepository = equipamentoRepository;
    }

    public List<EquipamentoResponse> listar() {
        return equipamentoRepository.findAll().stream().map(EquipamentoResponse::of).toList();
    }

    public EquipamentoResponse obterPorCodigo(String codigo) {
        String cod = textoObrigatorio(codigo, "Código é obrigatório", 30);
        Equipamento e = equipamentoRepository.findByCodigoIgnoreCase(cod)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "E_NAO_ENCONTRADO", "Equipamento não encontrado"));
        return EquipamentoResponse.of(e);
    }

    @Transactional
    public EquipamentoResponse criar(EquipamentoRequest req) {
        String codigo = textoObrigatorio(req.codigo(), "Código é obrigatório", 30);
        if (!codigo.matches("^[A-Za-z0-9._-]+$")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "E_VALIDACAO", "Código contém caracteres inválidos");
        }
        if (equipamentoRepository.existsByCodigoIgnoreCase(codigo)) {
            throw new ApiException(HttpStatus.CONFLICT, "E_DUPLICADO", "Código de equipamento já existe");
        }
        int quantidade = req.quantidade() == null ? 0 : req.quantidade();
        if (quantidade < 1 || quantidade > 9999) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "E_VALIDACAO", "Quantidade deve ser entre 1 e 9999");
        }
        String dataAquisicao = textoOpcional(req.dataAquisicao(), 20);
        if (dataAquisicao != null) {
            try { LocalDate.parse(dataAquisicao); }
            catch (DateTimeParseException e) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "E_VALIDACAO", "Data de aquisição deve estar no formato AAAA-MM-DD");
            }
        }
        Equipamento e = new Equipamento();
        e.setCodigo(codigo);
        e.setNome(textoObrigatorio(req.nome(), "Nome é obrigatório", 120));
        e.setTipo(textoOpcional(req.tipo(), 60));
        e.setCategoria(textoOpcional(req.categoria(), 60));
        e.setMarca(textoOpcional(req.marca(), 80));
        e.setNumeroSerie(textoOpcional(req.numeroSerie(), 80));
        e.setEstadoConservacao(textoOpcional(req.estadoConservacao(), 40));
        e.setObservacoes(textoOpcional(req.observacoes(), 500));
        e.setLocalizacao(textoOpcional(req.localizacao(), 120));
        e.setDataAquisicao(dataAquisicao);
        e.setFornecedor(textoOpcional(req.fornecedor(), 120));
        e.setImagemUri(textoOpcional(req.imagemUri(), 500));
        e.setQuantidade(quantidade);
        return EquipamentoResponse.of(equipamentoRepository.save(e));
    }

    private String textoObrigatorio(String valor, String mensagem, int max) {
        String v = valor == null ? "" : valor.trim();
        if (v.isEmpty() || v.length() > max) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "E_VALIDACAO", mensagem);
        }
        return v;
    }

    private String textoOpcional(String valor, int max) {
        if (valor == null) return null;
        String v = valor.trim();
        if (v.isEmpty()) return null;
        if (v.length() > max) throw new ApiException(HttpStatus.BAD_REQUEST, "E_VALIDACAO", "Campo excede o tamanho máximo");
        return v;
    }
}