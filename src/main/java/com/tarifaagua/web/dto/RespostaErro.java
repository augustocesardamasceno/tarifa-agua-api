package com.tarifaagua.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;
import java.util.List;

@Schema(name = "RespostaErro")
public record RespostaErro(
        OffsetDateTime dataHora,
        int status,
        String erro,
        String mensagem,
        String caminho,
        List<ViolacaoCampo> violacoes
) {
    public record ViolacaoCampo(String campo, String mensagem) {
    }

    public static RespostaErro of(int status, String erro, String mensagem, String caminho, List<ViolacaoCampo> violacoes) {
        return new RespostaErro(OffsetDateTime.now(), status, erro, mensagem, caminho, violacoes);
    }
}
