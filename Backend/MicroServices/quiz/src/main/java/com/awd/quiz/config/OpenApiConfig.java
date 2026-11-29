package com.awd.quiz.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI quizOpenAPI(@Value("${server.port:8083}") String port) {
        return new OpenAPI()
                .info(new Info()
                        .title("Quiz Microservice API")
                        .version("1.0.0")
                        .description("REST API to manage educational eco-quizzes and their questions.")
                        .contact(new Contact().name("AWD Team ESPRIT")))
                .servers(List.of(new Server().url("http://localhost:" + port).description("Local")));
    }
}
