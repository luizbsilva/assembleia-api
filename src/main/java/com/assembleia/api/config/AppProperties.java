package com.assembleia.api.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app")
public record AppProperties(Api api, Sessao sessao, Cpf cpf, Kafka kafka) {

    public record Api(@NotBlank String basePath) {
    }

    public record Sessao(@NotNull Integer duracaoPadraoMinutos) {
    }

    public record Cpf(@NotBlank String url) {
    }

    public record Kafka(Topics topics) {
    }

    public record Topics(@NotBlank String votoRegistrado, @NotBlank String sessaoEncerrada) {
    }
}
