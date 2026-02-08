package com.tarifaagua.web;

import com.tarifaagua.service.TabelaTarifariaService;
import com.tarifaagua.domain.CategoriaConsumidor;
import com.tarifaagua.web.dto.CriarTabelaTarifariaRequest;
import com.tarifaagua.web.dto.TabelaTarifariaResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tabelas-tarifarias")
@Tag(name = "Tabelas Tarifárias")
public class TabelaTarifariaController {
    private final TabelaTarifariaService servico;

    public TabelaTarifariaController(TabelaTarifariaService servico) {
        this.servico = servico;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Cria uma nova tabela tarifária completa",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Tabela tarifária com todas as categorias e faixas válidas",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            examples = @ExampleObject(
                                    name = "TabelaCompleta",
                                    value = """
                                            {
                                              "nome": "Tabela 2026",
                                              "categorias": [
                                                {"categoria": "COMERCIAL", "faixas": [
                                                  {"inicio": 0, "fim": 10, "valorUnitario": 1.00},
                                                  {"inicio": 11, "fim": 20, "valorUnitario": 2.00},
                                                  {"inicio": 21, "fim": 30, "valorUnitario": 2.00},
                                                  {"inicio": 31, "fim": 99999, "valorUnitario": 2.00}
                                                ]},
                                                {"categoria": "INDUSTRIAL", "faixas": [
                                                  {"inicio": 0, "fim": 10, "valorUnitario": 1.00},
                                                  {"inicio": 11, "fim": 20, "valorUnitario": 2.00},
                                                  {"inicio": 21, "fim": 30, "valorUnitario": 2.00},
                                                  {"inicio": 31, "fim": 99999, "valorUnitario": 2.00}
                                                ]},
                                                {"categoria": "PARTICULAR", "faixas": [
                                                  {"inicio": 0, "fim": 10, "valorUnitario": 1.00},
                                                  {"inicio": 11, "fim": 20, "valorUnitario": 2.00},
                                                  {"inicio": 21, "fim": 30, "valorUnitario": 2.00},
                                                  {"inicio": 31, "fim": 99999, "valorUnitario": 2.00}
                                                ]},
                                                {"categoria": "PÚBLICO", "faixas": [
                                                  {"inicio": 0, "fim": 10, "valorUnitario": 1.00},
                                                  {"inicio": 11, "fim": 20, "valorUnitario": 2.00},
                                                  {"inicio": 21, "fim": 30, "valorUnitario": 2.00},
                                                  {"inicio": 31, "fim": 99999, "valorUnitario": 2.00}
                                                ]}
                                              ]
                                            }"""
                            )
                    )
            ),
            responses = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "Tabela criada",
                            content = @Content(schema = @Schema(implementation = TabelaTarifariaResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Requisição inválida",
                            content = @Content(examples = @ExampleObject(value = "{\"message\":\"...\"}"))
                    )
            }
    )
    public TabelaTarifariaResponse criar(@Valid @RequestBody CriarTabelaTarifariaRequest request) {
        return servico.criar(request);
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Lista todas as tabelas tarifárias cadastradas")
    public List<TabelaTarifariaResponse> listar() {
        return servico.listar();
    }

    @GetMapping(params = "categoria", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Lista todas as tabelas tarifárias filtrando por categoria")
    public List<TabelaTarifariaResponse> listarPorCategoria(@RequestParam("categoria") CategoriaConsumidor categoria) {
        return servico.listarPorCategoria(categoria);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclusão lógica de uma tabela tarifária")
    public void excluir(@PathVariable("id") long id) {
        servico.excluirLogicamente(id);
    }
}
