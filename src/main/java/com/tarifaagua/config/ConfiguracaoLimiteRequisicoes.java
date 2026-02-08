package com.tarifaagua.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tarifaagua.web.dto.RespostaErro;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Configuration
@EnableConfigurationProperties(ConfiguracaoLimiteRequisicoes.PropriedadesLimiteRequisicoes.class)
public class ConfiguracaoLimiteRequisicoes {

    @Bean
    public FiltroLimiteRequisicoesCalculos filtroLimiteRequisicoesCalculos(PropriedadesLimiteRequisicoes propriedades, ObjectMapper mapeadorJson) {
        return new FiltroLimiteRequisicoesCalculos(propriedades, mapeadorJson);
    }

    @Bean
    public org.springframework.boot.web.servlet.FilterRegistrationBean<FiltroLimiteRequisicoesCalculos> registrarFiltroLimiteRequisicoesCalculos(FiltroLimiteRequisicoesCalculos filtro) {
        var registration = new org.springframework.boot.web.servlet.FilterRegistrationBean<FiltroLimiteRequisicoesCalculos>();
        registration.setFilter(filtro);
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        registration.setUrlPatterns(List.of("/api/calculos"));
        return registration;
    }

    @ConfigurationProperties(prefix = "tarifaagua.limite-requisicoes")
    public record PropriedadesLimiteRequisicoes(
            long capacidade,
            long tokensReposicao,
            Duration duracaoReposicao
    ) {
    }

    public static class FiltroLimiteRequisicoesCalculos extends OncePerRequestFilter {
        private final PropriedadesLimiteRequisicoes propriedades;
        private final ObjectMapper mapeadorJson;
        private final Map<String, Bucket> baldesPorIp = new ConcurrentHashMap<>();

        public FiltroLimiteRequisicoesCalculos(PropriedadesLimiteRequisicoes propriedades, ObjectMapper mapeadorJson) {
            this.propriedades = propriedades;
            this.mapeadorJson = mapeadorJson;
        }

        @Override
        protected boolean shouldNotFilter(HttpServletRequest request) {
            return !"POST".equalsIgnoreCase(request.getMethod());
        }

        @Override
        protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
                throws ServletException, IOException {
            String ipCliente = ipCliente(request);
            Bucket balde = baldesPorIp.computeIfAbsent(ipCliente, ignored -> newBucket(propriedades));

            ConsumptionProbe probe = balde.tryConsumeAndReturnRemaining(1);
            if (probe.isConsumed()) {
                filterChain.doFilter(request, response);
                return;
            }

            long waitSeconds = Math.max(1, TimeUnit.NANOSECONDS.toSeconds(probe.getNanosToWaitForRefill()));
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setHeader("Retry-After", String.valueOf(waitSeconds));

            RespostaErro body = RespostaErro.of(
                    HttpStatus.TOO_MANY_REQUESTS.value(),
                    "Muitas requisições",
                    "Limite de requisições excedido",
                    request.getRequestURI(),
                    List.of()
            );
            mapeadorJson.writeValue(response.getOutputStream(), body);
        }

        private static Bucket newBucket(PropriedadesLimiteRequisicoes propriedades) {
            Bandwidth limit = Bandwidth.builder()
                    .capacity(propriedades.capacidade())
                    .refillIntervally(propriedades.tokensReposicao(), propriedades.duracaoReposicao())
                    .build();
            return Bucket.builder().addLimit(limit).build();
        }

        private static String ipCliente(HttpServletRequest request) {
            String encaminhado = request.getHeader("X-Forwarded-For");
            if (encaminhado != null && !encaminhado.isBlank()) {
                int comma = encaminhado.indexOf(',');
                return (comma > 0 ? encaminhado.substring(0, comma) : encaminhado).trim();
            }
            return request.getRemoteAddr();
        }
    }
}
