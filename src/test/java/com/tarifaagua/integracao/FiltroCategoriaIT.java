package com.tarifaagua.integracao;

import com.tarifaagua.domain.CategoriaConsumidor;
import com.tarifaagua.web.dto.CriarTabelaTarifariaRequest;
import com.tarifaagua.web.dto.TabelaTarifariaResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.DirtiesContext;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class FiltroCategoriaIT extends TesteIntegracaoBase {

    @BeforeEach
    void setUp() {
        desabilitarErrosRestTemplate();
    }

    @Test
    void listarPorCategoria_deveRetornarSomenteCategoriaFiltrada() {
        criarTabelaTarifariaPadrao();

        ResponseEntity<TabelaTarifariaResponse[]> response = restTemplate.getForEntity(
                url("/api/tabelas-tarifarias?categoria=INDUSTRIAL"),
                TabelaTarifariaResponse[].class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).isNotEmpty();
        assertThat(response.getBody())
                .allSatisfy(tabela -> {
                    assertThat(tabela.categorias()).hasSize(1);
                    assertThat(tabela.categorias().getFirst().categoria()).isEqualTo(CategoriaConsumidor.INDUSTRIAL);
                });
        assertThat(Arrays.stream(response.getBody())
                .map(TabelaTarifariaResponse::nome)
                .toList()).contains("Tabela Filtro");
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
                new CriarTabelaTarifariaRequest("Tabela Filtro", categorias),
                TabelaTarifariaResponse.class
        );
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }
}
