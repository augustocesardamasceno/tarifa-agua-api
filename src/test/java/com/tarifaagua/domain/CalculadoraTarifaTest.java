package com.tarifaagua.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CalculadoraTarifaTest {

    @Test
    void calculaProgressivamente_exemploIndustrial_consumo18() {
        CalculadoraTarifa calculadora = new CalculadoraTarifa();
        List<CalculadoraTarifa.Faixa> faixas = List.of(
                new CalculadoraTarifa.Faixa(0, 10, new BigDecimal("1.00")),
                new CalculadoraTarifa.Faixa(11, 20, new BigDecimal("2.00")),
                new CalculadoraTarifa.Faixa(21, 99999, new BigDecimal("3.00"))
        );

        CalculadoraTarifa.ResultadoCalculo resultado = calculadora.calcular(18, faixas);

        assertThat(resultado.consumoTotal()).isEqualTo(18);
        assertThat(resultado.valorTotal()).isEqualByComparingTo("26.00");
        assertThat(resultado.detalhamento()).hasSize(2);
        assertThat(resultado.detalhamento().get(0).m3Cobrados()).isEqualTo(10);
        assertThat(resultado.detalhamento().get(0).subtotal()).isEqualByComparingTo("10.00");
        assertThat(resultado.detalhamento().get(1).m3Cobrados()).isEqualTo(8);
        assertThat(resultado.detalhamento().get(1).subtotal()).isEqualByComparingTo("16.00");
    }

    @Test
    void faixa0a10_comConsumo10_cobra10Nao11() {
        CalculadoraTarifa calculadora = new CalculadoraTarifa();
        List<CalculadoraTarifa.Faixa> faixas = List.of(
                new CalculadoraTarifa.Faixa(0, 10, new BigDecimal("1.00")),
                new CalculadoraTarifa.Faixa(11, 99999, new BigDecimal("2.00"))
        );

        CalculadoraTarifa.ResultadoCalculo resultado = calculadora.calcular(10, faixas);

        assertThat(resultado.valorTotal()).isEqualByComparingTo("10.00");
        assertThat(resultado.detalhamento()).hasSize(1);
        assertThat(resultado.detalhamento().getFirst().m3Cobrados()).isEqualTo(10);
    }
}
