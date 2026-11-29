package com.awd.gateway;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import org.springframework.web.util.pattern.PathPatternParser;

import java.util.Arrays;

/**
 * Configuration class responsible for handling CORS (Cross-Origin Resource Sharing).
 *
 * When a frontend application (e.g., Angular running on localhost:4200) calls the Gateway,
 * the browser blocks the request by default because they have different origins.
 * CORS configuration allows us to explicitly authorize these cross-origin requests.
 */
@Configuration
public class CorsConfig {

    @Bean
    public CorsWebFilter corsWebFilter() {

        CorsConfiguration corsConfig = new CorsConfiguration();

        // Allow Angular frontend dev server
        corsConfig.setAllowedOrigins(Arrays.asList("http://localhost:4200"));

        // Allow standard HTTP methods
        corsConfig.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));

        // Allow all headers
        corsConfig.setAllowedHeaders(Arrays.asList("*"));

        // No credentials needed (must be false when allowedOrigins is "*")
        corsConfig.setAllowCredentials(false);

        // Cache preflight responses for 1 hour
        corsConfig.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource(new PathPatternParser());

        // Apply to all routes exposed by the Gateway
        source.registerCorsConfiguration("/**", corsConfig);

        return new CorsWebFilter(source);
    }
}
