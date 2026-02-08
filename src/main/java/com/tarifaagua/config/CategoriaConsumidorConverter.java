package com.tarifaagua.config;

import com.tarifaagua.domain.CategoriaConsumidor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class CategoriaConsumidorConverter implements Converter<String, CategoriaConsumidor> {
    @Override
    public CategoriaConsumidor convert(String source) {
        return CategoriaConsumidor.from(source);
    }
}
