package com.assembleia.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Assembleia API")
                        .description("API para gerenciamento de pautas e votacoes")
                        .version("v1")
                        .contact(new Contact().name("Time Backend").email("backend@exemplo.com")))
                .addServersItem(new Server().url("http://localhost:8080").description("Local"));
    }
}
