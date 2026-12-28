package com.awd.schoolclass.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * Synchronous call to user-service (secured with Keycloak).
 * The caller's token is passed explicitly: the circuit breaker runs the Feign call in another thread,
 * so a RequestInterceptor reading the current HTTP request could not see the Authorization header.
 */
@FeignClient(name = "user-service", path = "/api/users")
public interface UserClient {
    @GetMapping("/{id}")
    UserResponse getUser(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
                         @PathVariable("id") String id);
}
