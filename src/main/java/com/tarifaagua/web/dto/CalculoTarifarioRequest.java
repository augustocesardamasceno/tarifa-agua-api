package com.tarifaagua.web.dto;

import com.tarifaagua.domain.CategoriaConsumidor;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

@Schema(name = "CalculoTarifarioRequest")
public record CalculoTarifarioRequest(
        @NotNull(message = "categoria é obrigatória")
        CategoriaConsumidor categoria,

        @NotNull(message = "consumo é obrigatório")
        @PositiveOrZero(message = "consumo deve ser >= 0")
        @Schema(example = "18")
        Integer consumo
) {
}
