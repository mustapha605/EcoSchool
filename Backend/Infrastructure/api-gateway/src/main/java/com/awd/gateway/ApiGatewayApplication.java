package com.awd.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }

    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
        // EUREKA + Gateway
        // roundRobin: LoadBalancer
        return builder.routes()
                .route("challenge-service", r -> r.path("/api/challenges/**", "/api/challenge/**", "/api/submissions/**")
                        .uri("lb://CHALLENGE-SERVICE"))
                .route("school-class-service", r -> r.path("/api/schools/**", "/api/classes/**", "/api/pupils/**")
                        .uri("lb://SCHOOL-CLASS-SERVICE"))
                .route("quiz-service", r -> r.path("/api/quizzes/**", "/api/quiz/**")
                        .uri("lb://QUIZ-SERVICE"))
                .route("scoring-service", r -> r.path("/api/scoring/**")
                        .uri("lb://SCORING-SERVICE"))
                .route("user-service", r -> r.path("/api/users/**")
                        .uri("lb://USER-SERVICE"))
                .build();
    }
}
