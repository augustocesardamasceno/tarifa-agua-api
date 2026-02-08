package com.tarifaagua.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.text.Normalizer;
import java.util.Locale;

public enum CategoriaConsumidor {
    COMERCIAL,
    INDUSTRIAL,
    PARTICULAR,
    PUBLICO;

    @JsonCreator
    public static CategoriaConsumidor from(String value) {
        if (value == null) {
            return null;
        }
        String normalized = Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return CategoriaConsumidor.valueOf(normalized.trim().toUpperCase(Locale.ROOT));
    }

    @JsonValue
    public String toJson() {
        return this == PUBLICO ? "PÚBLICO" : name();
    }
}
