package com.tarifaagua.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ValidadorTabelaTarifariaTest {
    private final ValidadorTabelaTarifaria validador = new ValidadorTabelaTarifaria();
    private static final int MAX_FIM = ValidadorTabelaTarifaria.MIN_ULTIMO_FIM;

    @Test
    void rejeitaSobreposicao() {
        List<ValidadorTabelaTarifaria.CategoriaDef> defs = tabelaComFaixasIndustriais(List.of(
                new ValidadorTabelaTarifaria.FaixaDef(0, 10, new BigDecimal("1.00")),
                new ValidadorTabelaTarifaria.FaixaDef(9, 99999, new BigDecimal("2.00"))
        ));

        assertThatThrownBy(() -> validador.validar(defs))
                .isInstanceOf(ValidadorTabelaTarifaria.ExcecaoValidacao.class)
                .hasMessageContaining("sobreposição");
    }

    @Test
    void rejeitaBuracoEntreFaixas() {
        List<ValidadorTabelaTarifaria.CategoriaDef> defs = tabelaComFaixasIndustriais(List.of(
                new ValidadorTabelaTarifaria.FaixaDef(0, 10, new BigDecimal("1.00")),
                new ValidadorTabelaTarifaria.FaixaDef(12, MAX_FIM, new BigDecimal("2.00"))
        ));

        assertThatThrownBy(() -> validador.validar(defs))
                .isInstanceOf(ValidadorTabelaTarifaria.ExcecaoValidacao.class)
                .hasMessageContaining("buraco");
    }

    @Test
    void rejeitaNaoIniciarEmZero() {
        List<ValidadorTabelaTarifaria.CategoriaDef> defs = tabelaComFaixasIndustriais(List.of(
                new ValidadorTabelaTarifaria.FaixaDef(1, 10, new BigDecimal("1.00")),
                new ValidadorTabelaTarifaria.FaixaDef(11, MAX_FIM, new BigDecimal("2.00"))
        ));

        assertThatThrownBy(() -> validador.validar(defs))
                .isInstanceOf(ValidadorTabelaTarifaria.ExcecaoValidacao.class)
                .hasMessageContaining("iniciar em 0");
    }

    @Test
    void rejeitaInicioMaiorOuIgualFim() {
        List<ValidadorTabelaTarifaria.CategoriaDef> defs = tabelaComFaixasIndustriais(List.of(
                new ValidadorTabelaTarifaria.FaixaDef(0, 0, new BigDecimal("1.00")),
                new ValidadorTabelaTarifaria.FaixaDef(11, MAX_FIM, new BigDecimal("2.00"))
        ));

        assertThatThrownBy(() -> validador.validar(defs))
                .isInstanceOf(ValidadorTabelaTarifaria.ExcecaoValidacao.class)
                .hasMessageContaining("inicio >= fim");
    }

    @Test
    void rejeitaSemCoberturaSuficiente() {
        List<ValidadorTabelaTarifaria.CategoriaDef> defs = tabelaComFaixasIndustriais(List.of(
                new ValidadorTabelaTarifaria.FaixaDef(0, 10, new BigDecimal("1.00")),
                new ValidadorTabelaTarifaria.FaixaDef(11, 100, new BigDecimal("2.00"))
        ));

        assertThatThrownBy(() -> validador.validar(defs))
                .isInstanceOf(ValidadorTabelaTarifaria.ExcecaoValidacao.class)
                .hasMessageContaining("última faixa fim >= " + ValidadorTabelaTarifaria.MIN_ULTIMO_FIM);
    }

    private static List<ValidadorTabelaTarifaria.CategoriaDef> tabelaComFaixasIndustriais(List<ValidadorTabelaTarifaria.FaixaDef> industrial) {
        ValidadorTabelaTarifaria.FaixaDef faixaPadrao = new ValidadorTabelaTarifaria.FaixaDef(0, MAX_FIM, new BigDecimal("1.00"));
        return List.of(
                new ValidadorTabelaTarifaria.CategoriaDef(CategoriaConsumidor.COMERCIAL, List.of(faixaPadrao)),
                new ValidadorTabelaTarifaria.CategoriaDef(CategoriaConsumidor.INDUSTRIAL, industrial),
                new ValidadorTabelaTarifaria.CategoriaDef(CategoriaConsumidor.PARTICULAR, List.of(faixaPadrao)),
                new ValidadorTabelaTarifaria.CategoriaDef(CategoriaConsumidor.PUBLICO, List.of(faixaPadrao))
        );
    }
}
