package com.awd.user;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
@Tag(name = "Users", description = "Endpoints for managing users and authenticated profiles")
public class UserController {

    @GetMapping("/users/hello")
    @Operation(summary = "Hello endpoint (Atelier Eureka/Observabilite)")
    public ResponseEntity<Map<String, String>> hello() {
        return ResponseEntity.ok(Map.of("message", "hello I'm microservice user"));
    }

    @GetMapping("/users/health")
    @Operation(summary = "Service health status")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "user-service running", "identityProvider", "Keycloak"));
    }

    @GetMapping("/users/me")
    @Operation(summary = "Get currently authenticated user details from JWT")
    public ResponseEntity<Map<String, Object>> me(@AuthenticationPrincipal Jwt jwt) {
        if (jwt == null) {
            return ResponseEntity.ok(Map.of("message", "anonymous user"));
        }
        return ResponseEntity.ok(Map.of(
                "id", jwt.getSubject(),
                "username", jwt.getClaimAsString("preferred_username") != null ? jwt.getClaimAsString("preferred_username") : "",
                "email", jwt.getClaimAsString("email") != null ? jwt.getClaimAsString("email") : "",
                "roles", jwt.getClaimAsMap("realm_access") != null ? jwt.getClaimAsMap("realm_access") : Map.of()
        ));
    }
}
