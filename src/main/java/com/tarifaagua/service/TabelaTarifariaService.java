package com.tarifaagua.service;

import com.tarifaagua.domain.CategoriaConsumidor;
import com.tarifaagua.domain.ValidadorTabelaTarifaria;
import com.tarifaagua.persistence.TabelaTarifariaRepository;
import com.tarifaagua.persistence.entity.CategoriaTarifariaEntity;
import com.tarifaagua.persistence.entity.FaixaConsumoEntity;
import com.tarifaagua.persistence.entity.TabelaTarifariaEntity;
import com.tarifaagua.web.dto.CriarTabelaTarifariaRequest;
import com.tarifaagua.web.dto.TabelaTarifariaResponse;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.List;

@Service
public class TabelaTarifariaService {
    private final TabelaTarifariaRepository repositorio;
    private final ValidadorTabelaTarifaria validador;

    public TabelaTarifariaService(TabelaTarifariaRepository repositorio, ValidadorTabelaTarifaria validador) {
        this.repositorio = repositorio;
        this.validador = validador;
    }

    @Transactional
    public TabelaTarifariaResponse criar(CriarTabelaTarifariaRequest request) {
        validador.validar(request.categorias().stream()
                .map(c -> new ValidadorTabelaTarifaria.CategoriaDef(
                        c.categoria(),
                        c.faixas().stream()
                                .map(f -> new ValidadorTabelaTarifaria.FaixaDef(f.inicio(), f.fim(), f.valorUnitario()))
                                .toList()
                ))
                .toList());

        repositorio.desativarTodasVigentes();

        TabelaTarifariaEntity tabela = new TabelaTarifariaEntity();
        tabela.setNome(request.nome());
        tabela.setVigente(true);

        for (CriarTabelaTarifariaRequest.CategoriaRequest categoriaRequest : request.categorias()) {
            CategoriaTarifariaEntity categoriaEntity = new CategoriaTarifariaEntity();
            categoriaEntity.setTabelaTarifaria(tabela);
            categoriaEntity.setCategoria(categoriaRequest.categoria());

            for (CriarTabelaTarifariaRequest.FaixaRequest faixaRequest : categoriaRequest.faixas()) {
                FaixaConsumoEntity faixaEntity = new FaixaConsumoEntity();
                faixaEntity.setCategoriaTarifaria(categoriaEntity);
                faixaEntity.setInicio(faixaRequest.inicio());
                faixaEntity.setFim(faixaRequest.fim());
                faixaEntity.setValorUnitario(escala2(faixaRequest.valorUnitario()));
                categoriaEntity.getFaixas().add(faixaEntity);
            }

            tabela.getCategorias().add(categoriaEntity);
        }

        TabelaTarifariaEntity salva = repositorio.save(tabela);
        return paraResponse(salva);
    }

    @Transactional
    public List<TabelaTarifariaResponse> listar() {
        return repositorio.findAll().stream()
                .map(this::paraResponse)
                .toList();
    }

    @Transactional
    public List<TabelaTarifariaResponse> listarPorCategoria(CategoriaConsumidor categoria) {
        return repositorio.findAll().stream()
                .filter(entity -> entity.getCategorias().stream()
                        .anyMatch(c -> c.getCategoria() == categoria))
                .map(entity -> paraResponse(entity, categoria))
                .toList();
    }

    @Transactional
    public void excluirLogicamente(long id) {
        TabelaTarifariaEntity entity = repositorio.findById(id)
                .orElseThrow(() -> new TabelaTarifariaNaoEncontradaException("Tabela tarifária não encontrada: " + id));

        entity.setVigente(false);
        if (entity.getDeletedAt() == null) {
            entity.setDeletedAt(OffsetDateTime.now());
        }
        repositorio.save(entity);
    }

    private TabelaTarifariaResponse paraResponse(TabelaTarifariaEntity entity) {
        return paraResponse(entity, null);
    }

    private TabelaTarifariaResponse paraResponse(TabelaTarifariaEntity entity, CategoriaConsumidor filtro) {
        return new TabelaTarifariaResponse(
                entity.getId(),
                entity.getNome(),
                entity.isVigente(),
                entity.getCreatedAt(),
                entity.getDeletedAt(),
                entity.getCategorias().stream()
                        .filter(c -> filtro == null || c.getCategoria() == filtro)
                        .map(c -> new TabelaTarifariaResponse.CategoriaResponse(
                                c.getCategoria(),
                                c.getFaixas().stream()
                                        .map(f -> new TabelaTarifariaResponse.FaixaResponse(
                                                f.getInicio(),
                                                f.getFim(),
                                                f.getValorUnitario()
                                        ))
                                        .toList()
                        ))
                        .toList()
        );
    }

    private static BigDecimal escala2(BigDecimal value) {
        if (value == null) {
            return null;
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    public static class TabelaTarifariaNaoEncontradaException extends RuntimeException {
        public TabelaTarifariaNaoEncontradaException(String message) {
            super(message);
        }
    }
}
