package com.tarifaagua.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.tarifaagua.domain.CalculadoraTarifa;
import com.tarifaagua.persistence.TabelaTarifariaRepository;
import com.tarifaagua.persistence.entity.CategoriaTarifariaEntity;
import com.tarifaagua.persistence.entity.FaixaConsumoEntity;
import com.tarifaagua.persistence.entity.TabelaTarifariaEntity;
import com.tarifaagua.web.dto.CalculoTarifarioRequest;
import com.tarifaagua.web.dto.CalculoTarifarioResponse;

import jakarta.transaction.Transactional;

@Service
public class CalculoTarifarioService {
    private final TabelaTarifariaRepository repositorio;
    private final CalculadoraTarifa calculadora;

    public CalculoTarifarioService(TabelaTarifariaRepository repositorio, CalculadoraTarifa calculadora) {
        this.repositorio = repositorio;
        this.calculadora = calculadora;
    }

    @Transactional
    public CalculoTarifarioResponse calcular(CalculoTarifarioRequest request) {
        TabelaTarifariaEntity tabela = repositorio.buscarTabelaTarifariaVigente()
                .orElseThrow(() -> new TabelaTarifariaVigenteNaoEncontradaException(
                        "Nenhuma tabela tarifária vigente disponível"));

        CategoriaTarifariaEntity categoria = tabela.getCategorias().stream()
                .filter(c -> c.getCategoria() == request.categoria())
                .findFirst()
                .orElseThrow(() -> new CategoriaNaoEncontradaException(
                        "Categoria não encontrada na tabela vigente: " + request.categoria()));

        int consumoTotal = request.consumo();
        int maxFim = categoria.getFaixas().stream()
                .mapToInt(FaixaConsumoEntity::getFim)
                .max()
                .orElse(0);

        if (consumoTotal > maxFim) {
            throw new ConsumoForaDasFaixasException(
                    "Consumo informado (" + consumoTotal + ") excede o último limite da tabela: " + maxFim);
        }

        List<CalculadoraTarifa.Faixa> faixas = categoria.getFaixas().stream()
                .map(this::paraFaixa)
                .toList();

        CalculadoraTarifa.ResultadoCalculo resultado = calculadora.calcular(consumoTotal, faixas);

        return new CalculoTarifarioResponse(
                request.categoria(),
                resultado.consumoTotal(),
                resultado.valorTotal(),
                resultado.detalhamento().stream()
                        .map(item -> new CalculoTarifarioResponse.DetalhamentoItem(
                                new CalculoTarifarioResponse.Faixa(item.faixa().inicio(), item.faixa().fim()),
                                item.m3Cobrados(),
                                item.valorUnitario(),
                                item.subtotal()))
                        .toList());
    }

    private CalculadoraTarifa.Faixa paraFaixa(FaixaConsumoEntity entity) {
        return new CalculadoraTarifa.Faixa(entity.getInicio(), entity.getFim(), entity.getValorUnitario());
    }

    public static class TabelaTarifariaVigenteNaoEncontradaException extends RuntimeException {
        public TabelaTarifariaVigenteNaoEncontradaException(String message) {
            super(message);
        }
    }

    public static class CategoriaNaoEncontradaException extends RuntimeException {
        public CategoriaNaoEncontradaException(String message) {
            super(message);
        }
    }
}
