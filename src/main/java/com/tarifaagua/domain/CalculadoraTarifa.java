package com.tarifaagua.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Component;

@Component
public class CalculadoraTarifa {
    public record Faixa(int inicio, int fim, BigDecimal valorUnitario) {
        public Faixa {
            Objects.requireNonNull(valorUnitario, "valorUnitario");
        }
    }

    public record ItemDetalhamento(Faixa faixa, int m3Cobrados, BigDecimal valorUnitario, BigDecimal subtotal) {
        public ItemDetalhamento {
            Objects.requireNonNull(faixa, "faixa");
            Objects.requireNonNull(valorUnitario, "valorUnitario");
            Objects.requireNonNull(subtotal, "subtotal");
        }
    }

    public record ResultadoCalculo(int consumoTotal, BigDecimal valorTotal, List<ItemDetalhamento> detalhamento) {
        public ResultadoCalculo {
            Objects.requireNonNull(valorTotal, "valorTotal");
            Objects.requireNonNull(detalhamento, "detalhamento");
        }
    }

    public ResultadoCalculo calcular(int consumoTotal, List<Faixa> faixas) {
        if (consumoTotal < 0) {
            throw new IllegalArgumentException("consumoTotal deve ser >= 0");
        }
        Objects.requireNonNull(faixas, "faixas");
        if (faixas.isEmpty()) {
            return new ResultadoCalculo(consumoTotal, BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP), List.of());
        }

        List<ItemDetalhamento> detalhamento = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        for (Faixa faixa : faixas) {
            int m3Cobrados = calcularM3Cobrados(consumoTotal, faixa);
            if (m3Cobrados == 0) {
                continue;
            }

            BigDecimal valorUnitario = faixa.valorUnitario().setScale(2, RoundingMode.HALF_UP);
            BigDecimal subtotal = valorUnitario
                    .multiply(BigDecimal.valueOf(m3Cobrados))
                    .setScale(2, RoundingMode.HALF_UP);

            detalhamento.add(new ItemDetalhamento(faixa, m3Cobrados, valorUnitario, subtotal));
            total = total.add(subtotal).setScale(2, RoundingMode.HALF_UP);
        }

        return new ResultadoCalculo(consumoTotal, total, Collections.unmodifiableList(detalhamento));
    }

    private static int calcularM3Cobrados(int consumoTotal, Faixa faixa) {
        if (consumoTotal <= 0) {
            return 0;
        }
        int inicio = faixa.inicio();
        int fim = faixa.fim();
        int inicioCobranca = (inicio == 0) ? 1 : inicio;

        if (consumoTotal < inicioCobranca) {
            return 0;
        }
        int upper = Math.min(consumoTotal, fim);
        return Math.max(0, upper - inicioCobranca + 1);
    }

}
