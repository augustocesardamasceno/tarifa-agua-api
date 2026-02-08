package com.tarifaagua.integracao;

import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import com.tarifaagua.domain.CategoriaConsumidor;
import com.tarifaagua.web.dto.CalculoTarifarioRequest;
import com.tarifaagua.web.dto.CriarTabelaTarifariaRequest;
import com.tarifaagua.web.dto.TabelaTarifariaResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.DirtiesContext;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class RetornoJsonCalculosIT extends TesteIntegracaoBase {

    @BeforeEach
    void setUp() {
        desabilitarErrosRestTemplate();
    }

    @Test
    void calcular_deveRetornarJsonNoFormatoEsperado() {
        criarTabelaTarifariaPadrao();

        ResponseEntity<String> response = restTemplate.postForEntity(
                url("/api/calculos"),
                new CalculoTarifarioRequest(CategoriaConsumidor.INDUSTRIAL, 18),
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

        DocumentContext ctx = JsonPath.parse(response.getBody());
        Map<String, Object> root = ctx.read("$");
        assertThat(root.keySet()).containsExactlyInAnyOrder("categoria", "consumoTotal", "valorTotal", "detalhamento");

        assertThat(ctx.read("$.categoria", String.class)).isEqualTo("INDUSTRIAL");
        assertThat(ctx.read("$.consumoTotal", Integer.class)).isEqualTo(18);
        assertThat(new BigDecimal(ctx.read("$.valorTotal").toString())).isEqualByComparingTo("26.00");

        assertThat(ctx.read("$.detalhamento.length()", Integer.class)).isEqualTo(2);

        assertThat(ctx.read("$.detalhamento[0].faixa.inicio", Integer.class)).isEqualTo(0);
        assertThat(ctx.read("$.detalhamento[0].faixa.fim", Integer.class)).isEqualTo(10);
        assertThat(ctx.read("$.detalhamento[0].m3Cobrados", Integer.class)).isEqualTo(10);
        assertThat(new BigDecimal(ctx.read("$.detalhamento[0].valorUnitario").toString())).isEqualByComparingTo("1.00");
        assertThat(new BigDecimal(ctx.read("$.detalhamento[0].subtotal").toString())).isEqualByComparingTo("10.00");

        assertThat(ctx.read("$.detalhamento[1].faixa.inicio", Integer.class)).isEqualTo(11);
        assertThat(ctx.read("$.detalhamento[1].faixa.fim", Integer.class)).isEqualTo(20);
        assertThat(ctx.read("$.detalhamento[1].m3Cobrados", Integer.class)).isEqualTo(8);
        assertThat(new BigDecimal(ctx.read("$.detalhamento[1].valorUnitario").toString())).isEqualByComparingTo("2.00");
        assertThat(new BigDecimal(ctx.read("$.detalhamento[1].subtotal").toString())).isEqualByComparingTo("16.00");
    }

    private void criarTabelaTarifariaPadrao() {
        CriarTabelaTarifariaRequest.FaixaRequest f1 = new CriarTabelaTarifariaRequest.FaixaRequest(0, 10, new BigDecimal("1.00"));
        CriarTabelaTarifariaRequest.FaixaRequest f2 = new CriarTabelaTarifariaRequest.FaixaRequest(11, 20, new BigDecimal("2.00"));
        CriarTabelaTarifariaRequest.FaixaRequest f3 = new CriarTabelaTarifariaRequest.FaixaRequest(21, 99999, new BigDecimal("3.00"));

        List<CriarTabelaTarifariaRequest.CategoriaRequest> categorias = List.of(
                new CriarTabelaTarifariaRequest.CategoriaRequest(CategoriaConsumidor.COMERCIAL, List.of(f1, f2, f3)),
                new CriarTabelaTarifariaRequest.CategoriaRequest(CategoriaConsumidor.INDUSTRIAL, List.of(f1, f2, f3)),
                new CriarTabelaTarifariaRequest.CategoriaRequest(CategoriaConsumidor.PARTICULAR, List.of(f1, f2, f3)),
                new CriarTabelaTarifariaRequest.CategoriaRequest(CategoriaConsumidor.PUBLICO, List.of(f1, f2, f3))
        );

        ResponseEntity<TabelaTarifariaResponse> created = restTemplate.postForEntity(
                url("/api/tabelas-tarifarias"),
                new CriarTabelaTarifariaRequest("Tabela JSON", categorias),
                TabelaTarifariaResponse.class
        );
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }
}
