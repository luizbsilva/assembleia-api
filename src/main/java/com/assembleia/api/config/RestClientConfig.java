package com.assembleia.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient restClient(RestClient.Builder builder, AppProperties properties) {
        return builder.baseUrl(properties.cpf().url()).build();
    }
}
