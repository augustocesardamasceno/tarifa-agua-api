package com.tarifaagua.web.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import com.tarifaagua.domain.CategoriaConsumidor;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class CalculoTarifarioResponseJsonTest {

    @Test
    void serializaNoFormatoEsperado() throws Exception {
        CalculoTarifarioResponse response = new CalculoTarifarioResponse(
                CategoriaConsumidor.INDUSTRIAL,
                18,
                new BigDecimal("26.00"),
                List.of(
                        new CalculoTarifarioResponse.DetalhamentoItem(
                                new CalculoTarifarioResponse.Faixa(0, 10),
                                10,
                                new BigDecimal("1.00"),
                                new BigDecimal("10.00")
                        ),
                        new CalculoTarifarioResponse.DetalhamentoItem(
                                new CalculoTarifarioResponse.Faixa(11, 20),
                                8,
                                new BigDecimal("2.00"),
                                new BigDecimal("16.00")
                        )
                )
        );

        ObjectMapper mapper = new ObjectMapper();
        String json = mapper.writeValueAsString(response);
        assertThat(json).contains("\"valorTotal\":26.00");
        assertThat(json).contains("\"valorUnitario\":1.00");
        assertThat(json).contains("\"subtotal\":10.00");

        DocumentContext ctx = JsonPath.parse(json);
        Map<String, Object> root = ctx.read("$");
        assertThat(root.keySet()).containsExactlyInAnyOrder("categoria", "consumoTotal", "valorTotal", "detalhamento");

        assertThat(ctx.read("$.categoria", String.class)).isEqualTo("INDUSTRIAL");
        assertThat(ctx.read("$.consumoTotal", Integer.class)).isEqualTo(18);
        assertThat(new BigDecimal(ctx.read("$.valorTotal").toString())).isEqualByComparingTo("26.00");

        List<?> detalhamento = ctx.read("$.detalhamento");
        assertThat(detalhamento).hasSize(2);

        Map<String, Object> faixa0 = ctx.read("$.detalhamento[0].faixa");
        assertThat(faixa0.keySet()).containsExactlyInAnyOrder("inicio", "fim");
        assertThat(ctx.read("$.detalhamento[0].faixa.inicio", Integer.class)).isEqualTo(0);
        assertThat(ctx.read("$.detalhamento[0].faixa.fim", Integer.class)).isEqualTo(10);
        assertThat(ctx.read("$.detalhamento[0].m3Cobrados", Integer.class)).isEqualTo(10);
        assertThat(new BigDecimal(ctx.read("$.detalhamento[0].valorUnitario").toString())).isEqualByComparingTo("1.00");
        assertThat(new BigDecimal(ctx.read("$.detalhamento[0].subtotal").toString())).isEqualByComparingTo("10.00");

        Map<String, Object> faixa1 = ctx.read("$.detalhamento[1].faixa");
        assertThat(faixa1.keySet()).containsExactlyInAnyOrder("inicio", "fim");
        assertThat(ctx.read("$.detalhamento[1].faixa.inicio", Integer.class)).isEqualTo(11);
        assertThat(ctx.read("$.detalhamento[1].faixa.fim", Integer.class)).isEqualTo(20);
        assertThat(ctx.read("$.detalhamento[1].m3Cobrados", Integer.class)).isEqualTo(8);
        assertThat(new BigDecimal(ctx.read("$.detalhamento[1].valorUnitario").toString())).isEqualByComparingTo("2.00");
        assertThat(new BigDecimal(ctx.read("$.detalhamento[1].subtotal").toString())).isEqualByComparingTo("16.00");
    }
}
