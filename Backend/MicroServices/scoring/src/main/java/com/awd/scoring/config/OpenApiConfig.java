package com.awd.scoring.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI scoringOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Scoring Microservice API")
                        .description("Microservice managing eco-scores, point calculations and class leaderboards")
                        .version("1.0.0")
                        .contact(new Contact().name("AWD Team ESPRIT")));
    }
}
