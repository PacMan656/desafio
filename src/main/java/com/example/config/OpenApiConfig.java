package com.example.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI couponApiOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Desafio Coupon API")
                        .description("API para gerenciamento de cupons do desafio técnico")
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("Marcos Felipe")
                                .email("marcosfelipe65@hotmail.com"))
                        .license(new License()
                                .name("Uso interno")))
                .externalDocs(new ExternalDocumentation()
                        .description("Documentação de referência")
                        .url("https://n1m0i5k0zu.apidog.io/"));
    }
}