package com.tarifaagua.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfiguracaoOpenApi {
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Tarifa Água API")
                        .description("API de Tabela Tarifária de Água (PostgreSQL + Flyway + cálculo progressivo por faixas).")
                        .version("v1"));
    }
}
