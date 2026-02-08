package com.tarifaagua.web.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.tarifaagua.domain.CategoriaConsumidor;
import com.tarifaagua.web.json.BigDecimalScale2Serializer;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Schema(name = "TabelaTarifariaResponse")
public record TabelaTarifariaResponse(
        Long id,
        String nome,
        boolean vigente,
        OffsetDateTime createdAt,
        OffsetDateTime deletedAt,
        List<CategoriaResponse> categorias
) {
    public record CategoriaResponse(
            CategoriaConsumidor categoria,
            List<FaixaResponse> faixas
    ) {
    }

    public record FaixaResponse(
            int inicio,
            int fim,
            @JsonSerialize(using = BigDecimalScale2Serializer.class)
            BigDecimal valorUnitario
    ) {
    }
}
