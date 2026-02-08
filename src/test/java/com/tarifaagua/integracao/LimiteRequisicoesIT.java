package com.tarifaagua.integracao;

import com.tarifaagua.domain.CategoriaConsumidor;
import com.tarifaagua.web.dto.CalculoTarifarioRequest;
import com.tarifaagua.web.dto.CalculoTarifarioResponse;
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

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "tarifaagua.limite-requisicoes.capacidade=5",
                "tarifaagua.limite-requisicoes.tokensReposicao=5",
                "tarifaagua.limite-requisicoes.duracaoReposicao=PT1M"
        }
)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class LimiteRequisicoesIT extends TesteIntegracaoBase {

    @BeforeEach
    void setUp() {
        desabilitarErrosRestTemplate();
    }

    @Test
    void excederLimiteDeRequisicoes_deveRetornar429() {
        criarTabelaTarifaria();

        CalculoTarifarioRequest request = new CalculoTarifarioRequest(CategoriaConsumidor.INDUSTRIAL, 18);

        for (int i = 0; i < 5; i++) {
            ResponseEntity<CalculoTarifarioResponse> ok = restTemplate.postForEntity(
                    url("/api/calculos"),
                    request,
                    CalculoTarifarioResponse.class
            );
            assertThat(ok.getStatusCode()).isEqualTo(HttpStatus.OK);
        }

        ResponseEntity<String> limited = restTemplate.postForEntity(
                url("/api/calculos"),
                request,
                String.class
        );
        assertThat(limited.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
    }

    private void criarTabelaTarifaria() {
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
                new CriarTabelaTarifariaRequest("Tabela Teste RL", categorias),
                TabelaTarifariaResponse.class
        );
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }
}
