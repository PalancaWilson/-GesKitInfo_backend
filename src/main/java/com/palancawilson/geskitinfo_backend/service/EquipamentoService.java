package com.palancawilson.geskitinfo_backend.service;

import com.palancawilson.geskitinfo_backend.domain.Equipamento;
import com.palancawilson.geskitinfo_backend.dto.EquipamentoRequest;
import com.palancawilson.geskitinfo_backend.dto.EquipamentoResponse;
import com.palancawilson.geskitinfo_backend.exception.ApiException;
import com.palancawilson.geskitinfo_backend.repository.EquipamentoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
        Equipamento e = equipamentoRepository.findByCodigoIgnoreCase(codigo)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "E_NAO_ENCONTRADO", "Equipamento não encontrado"));
        return EquipamentoResponse.of(e);
    }

    @Transactional
    public EquipamentoResponse criar(EquipamentoRequest req) {
        if (equipamentoRepository.existsByCodigoIgnoreCase(req.codigo())) {
            throw new ApiException(HttpStatus.CONFLICT, "E_DUPLICADO", "Código de equipamento já existe");
        }
        Equipamento e = new Equipamento();
        e.setCodigo(req.codigo().trim());
        e.setNome(req.nome().trim());
        e.setTipo(req.tipo());
        e.setCategoria(req.categoria());
        e.setMarca(req.marca());
        e.setNumeroSerie(req.numeroSerie());
        e.setEstadoConservacao(req.estadoConservacao());
        e.setObservacoes(req.observacoes());
        e.setLocalizacao(req.localizacao());
        e.setDataAquisicao(req.dataAquisicao());
        e.setFornecedor(req.fornecedor());
        e.setImagemUri(req.imagemUri());
        e.setQuantidade(req.quantidade() != null ? req.quantidade() : 1);
        return EquipamentoResponse.of(equipamentoRepository.save(e));
    }
}
