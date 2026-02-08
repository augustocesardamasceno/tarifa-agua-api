package com.tarifaagua.web.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.tarifaagua.domain.CategoriaConsumidor;
import com.tarifaagua.web.json.BigDecimalScale2Serializer;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

@Schema(name = "CalculoTarifarioResponse")
public record CalculoTarifarioResponse(
        CategoriaConsumidor categoria,
        int consumoTotal,
        @JsonSerialize(using = BigDecimalScale2Serializer.class)
        BigDecimal valorTotal,
        List<DetalhamentoItem> detalhamento
) {
    public record Faixa(int inicio, int fim) {
    }

    public record DetalhamentoItem(
            Faixa faixa,
            int m3Cobrados,
            @JsonSerialize(using = BigDecimalScale2Serializer.class)
            BigDecimal valorUnitario,
            @JsonSerialize(using = BigDecimalScale2Serializer.class)
            BigDecimal subtotal
    ) {
    }
}
