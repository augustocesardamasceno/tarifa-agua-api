package com.tarifaagua.web;

import com.tarifaagua.service.CalculoTarifarioService;
import com.tarifaagua.web.dto.CalculoTarifarioRequest;
import com.tarifaagua.web.dto.CalculoTarifarioResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/calculos")
@Tag(name = "Cálculos")
public class CalculoTarifarioController {
    private final CalculoTarifarioService servico;

    public CalculoTarifarioController(CalculoTarifarioService servico) {
        this.servico = servico;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Calcula a tarifa progressivamente por faixas",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(
                            examples = @ExampleObject(value = "{\"categoria\":\"INDUSTRIAL\",\"consumo\":18}")
                    )
            ),
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Cálculo realizado",
                            content = @Content(
                                    schema = @Schema(implementation = CalculoTarifarioResponse.class),
                                    examples = @ExampleObject(
                                            name = "ExemploCalculo",
                                            value = "{\n" +
                                                    "  \"categoria\": \"INDUSTRIAL\",\n" +
                                                    "  \"consumoTotal\": 18,\n" +
                                                    "  \"valorTotal\": 26.00,\n" +
                                                    "  \"detalhamento\": [\n" +
                                                    "    {\n" +
                                                    "      \"faixa\": {\"inicio\": 0, \"fim\": 10},\n" +
                                                    "      \"m3Cobrados\": 10,\n" +
                                                    "      \"valorUnitario\": 1.00,\n" +
                                                    "      \"subtotal\": 10.00\n" +
                                                    "    },\n" +
                                                    "    {\n" +
                                                    "      \"faixa\": {\"inicio\": 11, \"fim\": 20},\n" +
                                                    "      \"m3Cobrados\": 8,\n" +
                                                    "      \"valorUnitario\": 2.00,\n" +
                                                    "      \"subtotal\": 16.00\n" +
                                                    "    }\n" +
                                                    "  ]\n" +
                                                    "}"
                                    )
                            )
                    ),
                    @ApiResponse(
                            responseCode = "429",
                            description = "Limite de requisições excedido",
                            content = @Content(examples = @ExampleObject(value = "{\"status\":429,\"mensagem\":\"Limite de requisições excedido\"}"))
                    )
            }
    )
    public CalculoTarifarioResponse calcular(@Valid @RequestBody CalculoTarifarioRequest request) {
        return servico.calcular(request);
    }
}
