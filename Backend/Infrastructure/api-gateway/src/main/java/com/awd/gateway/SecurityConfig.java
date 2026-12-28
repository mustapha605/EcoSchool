package com.awd.gateway;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Mono;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Security with Keycloak (same principle as the course): the gateway protects the API.
 *
 * 1. The application gets a JWT from Keycloak (realm "eco-school", public client "eco-school-web").
 * 2. Every request carries the header "Authorization: Bearer <JWT>".
 * 3. The gateway downloads the Keycloak public keys (JWKS) once, then checks the signature, the expiry,
 *    the issuer and the role of each token, WITHOUT calling Keycloak on every request.
 * 4. The request is routed to the microservice (the token is forwarded), or answered 401 / 403.
 *
 * Realm roles: PUPIL, TEACHER, SCHOOL_ADMIN, ADMIN -> authorities ROLE_PUPIL, ROLE_TEACHER...
 * The first rule that matches wins: specific rules first, "authenticated" at the end.
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    private static final String PUPIL = "PUPIL";
    private static final String TEACHER = "TEACHER";
    private static final String SCHOOL_ADMIN = "SCHOOL_ADMIN";
    private static final String ADMIN = "ADMIN";

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                // CORS is handled by CorsConfig (CorsWebFilter); preflight OPTIONS requests are public
                .authorizeExchange(auth -> auth
                        // ---------- public: preflight, health, documentation, hello ----------
                        .pathMatchers(HttpMethod.OPTIONS).permitAll()
                        .pathMatchers("/actuator/**", "/swagger-ui.html", "/swagger-ui/**", "/webjars/**",
                                "/v3/api-docs/**", "/aggregate/**").permitAll()
                        .pathMatchers(HttpMethod.GET, "/api/*/hello", "/api/scoring/hello",
                                "/api/users/health").permitAll()

                        // ---------- MS1 school-class ----------
                        .pathMatchers(HttpMethod.POST, "/api/classes/*/pupils")
                                .hasAnyRole(SCHOOL_ADMIN, ADMIN, TEACHER)
                        .pathMatchers(HttpMethod.POST, "/api/schools", "/api/classes").hasAnyRole(SCHOOL_ADMIN, ADMIN)
                        .pathMatchers(HttpMethod.PUT, "/api/classes/*/teacher").hasAnyRole(SCHOOL_ADMIN, ADMIN)

                        // ---------- MS2 challenge ----------
                        .pathMatchers(HttpMethod.POST, "/api/challenges/*/submissions").hasRole(PUPIL)
                        .pathMatchers(HttpMethod.POST, "/api/challenges").hasAnyRole(TEACHER, ADMIN)
                        .pathMatchers(HttpMethod.PATCH, "/api/submissions/*/review").hasAnyRole(TEACHER, ADMIN)

                        // ---------- MS3 quiz ----------
                        .pathMatchers(HttpMethod.POST, "/api/quizzes/*/submit").hasRole(PUPIL)
                        .pathMatchers(HttpMethod.POST, "/api/quizzes", "/api/quizzes/**").hasAnyRole(TEACHER, ADMIN)
                        .pathMatchers(HttpMethod.PUT, "/api/quizzes/**").hasAnyRole(TEACHER, ADMIN)
                        .pathMatchers(HttpMethod.DELETE, "/api/quizzes/**").hasAnyRole(TEACHER, ADMIN)

                        // ---------- MS4 scoring: manual points, rewards and badges ----------
                        .pathMatchers(HttpMethod.POST, "/api/scoring/**").hasAnyRole(TEACHER, ADMIN)
                        .pathMatchers(HttpMethod.PUT, "/api/scoring/**").hasAnyRole(TEACHER, ADMIN)
                        .pathMatchers(HttpMethod.PATCH, "/api/scoring/**").hasAnyRole(TEACHER, ADMIN)
                        .pathMatchers(HttpMethod.DELETE, "/api/scoring/**").hasAnyRole(TEACHER, ADMIN)

                        // ---------- everything else (reads, user-service...): any logged-in user ----------
                        // user-service also checks its own rules (ADMIN, owner of the profile)
                        .anyExchange().authenticated())
                .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())))
                .build();
    }

    /** Keycloak puts the realm roles in the claim realm_access.roles: ["TEACHER", ...] -> ROLE_TEACHER. */
    @Bean
    public Converter<Jwt, Mono<AbstractAuthenticationToken>> jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(SecurityConfig::realmRoles);
        return new ReactiveJwtAuthenticationConverterAdapter(converter);
    }

    static Collection<GrantedAuthority> realmRoles(Jwt jwt) {
        Object realmAccess = jwt.getClaim("realm_access");
        if (!(realmAccess instanceof Map<?, ?> access) || !(access.get("roles") instanceof Collection<?> roles)) {
            return List.of();
        }
        return roles.stream()
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .map(role -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
                .toList();
    }
}
