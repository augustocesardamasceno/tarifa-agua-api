package com.tarifaagua.web.dto;

import com.tarifaagua.domain.CategoriaConsumidor;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

@Schema(name = "CriarTabelaTarifariaRequest")
public record CriarTabelaTarifariaRequest(
        @Schema(example = "Tabela 2026")
        @NotBlank(message = "nome é obrigatório")
        String nome,

        @NotEmpty(message = "categorias é obrigatório")
        @Valid
        List<CategoriaRequest> categorias
) {
    public record CategoriaRequest(
            @NotNull(message = "categoria é obrigatória")
            CategoriaConsumidor categoria,

            @NotEmpty(message = "faixas é obrigatório")
            @Valid
            List<FaixaRequest> faixas
    ) {
    }

    public record FaixaRequest(
            @Min(value = 0, message = "inicio deve ser >= 0")
            int inicio,

            @Min(value = 0, message = "fim deve ser >= 0")
            int fim,

            @NotNull(message = "valorUnitario é obrigatório")
            @DecimalMin(value = "0.00", message = "valorUnitario deve ser >= 0.00")
            @Schema(example = "1.00")
            BigDecimal valorUnitario
    ) {
    }
}
