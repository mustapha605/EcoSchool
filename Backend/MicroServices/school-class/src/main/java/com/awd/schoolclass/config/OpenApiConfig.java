package com.awd.schoolclass.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.OAuthFlow;
import io.swagger.v3.oas.models.security.OAuthFlows;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.Scopes;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI schoolClassOpenAPI() {
        OAuthFlow authorizationCode = new OAuthFlow()
                .authorizationUrl("http://localhost:8180/realms/eco-school/protocol/openid-connect/auth")
                .tokenUrl("http://localhost:8180/realms/eco-school/protocol/openid-connect/token")
                .scopes(new Scopes().addString("openid", "Sign in to Eco School"));
        SecurityScheme keycloakLogin = new SecurityScheme()
                .type(SecurityScheme.Type.OAUTH2)
                .flows(new OAuthFlows().authorizationCode(authorizationCode));
        return new OpenAPI()
                .components(new Components().addSecuritySchemes("bearerAuth", keycloakLogin))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .info(new Info()
                        .title("School & Class Microservice API")
                        .description("Microservice managing Schools, Classes, and Pupils for Eco-awareness platform")
                        .version("1.0.0")
                        .contact(new Contact().name("AWD Team ESPRIT")));
    }
}
