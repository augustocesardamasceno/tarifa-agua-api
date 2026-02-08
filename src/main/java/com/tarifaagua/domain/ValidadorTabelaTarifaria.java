package com.tarifaagua.domain;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.springframework.stereotype.Component;

@Component
public class ValidadorTabelaTarifaria {
    public static final int MIN_ULTIMO_FIM = 99999;

    public record FaixaDef(int inicio, int fim, BigDecimal valorUnitario) {
        public FaixaDef {
            Objects.requireNonNull(valorUnitario, "valorUnitario");
        }
    }

    public record CategoriaDef(CategoriaConsumidor categoria, List<FaixaDef> faixas) {
        public CategoriaDef {
            Objects.requireNonNull(categoria, "categoria");
            Objects.requireNonNull(faixas, "faixas");
        }
    }

    public static class ExcecaoValidacao extends RuntimeException {
        public ExcecaoValidacao(String message) {
            super(message);
        }
    }

    public void validar(List<CategoriaDef> categorias) {
        Objects.requireNonNull(categorias, "categorias");

        if (categorias.isEmpty()) {
            throw new ExcecaoValidacao("Deve informar as categorias e suas faixas");
        }

        Set<CategoriaConsumidor> vistos = new HashSet<>();
        for (CategoriaDef categoriaDef : categorias) {
            if (!vistos.add(categoriaDef.categoria())) {
                throw new ExcecaoValidacao("Categoria duplicada: " + categoriaDef.categoria());
            }
        }

        Set<CategoriaConsumidor> esperados = EnumSet.allOf(CategoriaConsumidor.class);
        if (!vistos.equals(esperados)) {
            Set<CategoriaConsumidor> faltando = EnumSet.copyOf(esperados);
            faltando.removeAll(vistos);
            if (!faltando.isEmpty()) {
                throw new ExcecaoValidacao("Categorias ausentes: " + faltando);
            }
        }

        for (CategoriaDef categoriaDef : categorias) {
            validarFaixas(categoriaDef.categoria(), categoriaDef.faixas());
        }
    }

    private void validarFaixas(CategoriaConsumidor categoria, List<FaixaDef> faixas) {
        if (faixas == null || faixas.isEmpty()) {
            throw new ExcecaoValidacao("Categoria " + categoria + " deve conter ao menos uma faixa");
        }

        List<FaixaDef> ordenadas = faixas.stream()
                .sorted(Comparator.comparingInt(FaixaDef::inicio))
                .toList();

        FaixaDef primeira = ordenadas.getFirst();
        if (primeira.inicio() != 0) {
            throw new ExcecaoValidacao("Categoria " + categoria + " deve iniciar em 0");
        }

        for (int i = 0; i < ordenadas.size(); i++) {
            FaixaDef faixa = ordenadas.get(i);
            if (faixa.inicio() < 0 || faixa.fim() < 0) {
                throw new ExcecaoValidacao("Categoria " + categoria + " não permite inicio/fim negativos");
            }
            if (faixa.inicio() >= faixa.fim()) {
                throw new ExcecaoValidacao("Categoria " + categoria + " possui faixa inválida (inicio >= fim): "
                        + faixa.inicio() + "-" + faixa.fim());
            }
            if (faixa.valorUnitario().compareTo(BigDecimal.ZERO) < 0) {
                throw new ExcecaoValidacao("Categoria " + categoria + " não permite valorUnitario negativo");
            }

            if (i > 0) {
                FaixaDef anterior = ordenadas.get(i - 1);
                int esperadoInicio = anterior.fim() + 1;
                if (faixa.inicio() != esperadoInicio) {
                    if (faixa.inicio() <= anterior.fim()) {
                        throw new ExcecaoValidacao(
                                "Categoria " + categoria + " possui sobreposição entre faixas " + anterior.inicio()
                                        + "-" + anterior.fim() + " e " + faixa.inicio() + "-" + faixa.fim());
                    }
                    throw new ExcecaoValidacao("Categoria " + categoria + " possui buraco entre faixas "
                            + anterior.inicio() + "-" + anterior.fim() + " e " + faixa.inicio() + "-" + faixa.fim());
                }
            }
        }

        FaixaDef ultima = ordenadas.getLast();
        if (ultima.fim() < MIN_ULTIMO_FIM) {
            throw new ExcecaoValidacao("Categoria " + categoria + " precisa cobrir consumo alto (última faixa fim >= " + MIN_ULTIMO_FIM + ")");
        }
    }

}
