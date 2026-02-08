package com.tarifaagua.integracao;

import com.tarifaagua.domain.CategoriaConsumidor;
import com.tarifaagua.web.dto.CalculoTarifarioRequest;
import com.tarifaagua.web.dto.CalculoTarifarioResponse;
import com.tarifaagua.web.dto.CriarTabelaTarifariaRequest;
import com.tarifaagua.web.dto.RespostaErro;
import com.tarifaagua.web.dto.TabelaTarifariaResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.DirtiesContext;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class FluxoTabelaTarifariaIT extends TesteIntegracaoBase {

    @BeforeEach
    void setUp() {
        desabilitarErrosRestTemplate();
    }

    @Test
    void criar_calcular_excluir_e_tentar_calcular_deve_falhar() {
        Long id = criarTabelaTarifaria();

        ResponseEntity<CalculoTarifarioResponse> calc = restTemplate.postForEntity(
                url("/api/calculos"),
                new CalculoTarifarioRequest(CategoriaConsumidor.INDUSTRIAL, 18),
                CalculoTarifarioResponse.class
        );

        assertThat(calc.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(calc.getBody()).isNotNull();
        assertThat(calc.getBody().valorTotal()).isEqualByComparingTo("26.00");

        ResponseEntity<Void> exclusao = restTemplate.exchange(
                url("/api/tabelas-tarifarias/" + id),
                HttpMethod.DELETE,
                HttpEntity.EMPTY,
                Void.class
        );
        assertThat(exclusao.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        ResponseEntity<RespostaErro> calcAfterDelete = restTemplate.postForEntity(
                url("/api/calculos"),
                new CalculoTarifarioRequest(CategoriaConsumidor.INDUSTRIAL, 18),
                RespostaErro.class
        );
        assertThat(calcAfterDelete.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    private Long criarTabelaTarifaria() {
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
                new CriarTabelaTarifariaRequest("Tabela Teste", categorias),
                TabelaTarifariaResponse.class
        );

        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(created.getBody()).isNotNull();
        assertThat(created.getBody().id()).isNotNull();
        return created.getBody().id();
    }
}
