package com.awd.user.controller;

import com.awd.user.dto.*;
import com.awd.user.entity.UserRole;
import com.awd.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "Persistent user profiles synchronized with Keycloak")
public class UserController {
    private final UserService users;
    public UserController(UserService users) { this.users = users; }

    @GetMapping("/hello") @Operation(summary = "Hello endpoint")
    public Map<String, String> hello() { return Map.of("message", "hello from user-service"); }
    @GetMapping("/health") @Operation(summary = "Service health status")
    public Map<String, String> health() { return Map.of("status", "user-service running", "identityProvider", "Keycloak"); }

    @GetMapping @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List user profiles (ADMIN)")
    public Page<UserResponse> list(@RequestParam(required = false) UserRole role, @RequestParam(required = false) Long schoolId,
                                   @RequestParam(required = false) Long classId, Pageable pageable) { return users.getUsers(role, schoolId, classId, pageable); }

    @GetMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN', 'SCHOOL_ADMIN') or @userSecurity.isOwner(#id, authentication)")
    @Operation(summary = "Get a profile (ADMIN or owner)")
    public UserResponse get(@PathVariable Long id) { return users.getUser(id); }

    @GetMapping("/me") @Operation(summary = "Get or provision the current user's local profile")
    public UserResponse me(@AuthenticationPrincipal Jwt jwt) { return users.getOrProvision(jwt); }

    @PutMapping("/me") @Operation(summary = "Update the current user's profile")
    public UserResponse updateMe(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody UserRequest request) { return users.updateCurrent(jwt, request); }

    @PatchMapping("/{id}/status") @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activate or deactivate a profile (ADMIN)")
    public UserResponse changeStatus(@PathVariable Long id, @Valid @RequestBody UserStatusRequest request) { return users.changeStatus(id, request.active()); }

    @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a profile (ADMIN)")
    public ResponseEntity<Void> delete(@PathVariable Long id) { users.delete(id); return ResponseEntity.noContent().build(); }

    @GetMapping("/statistics") @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Count profiles by role (ADMIN)")
    public UserStatisticsResponse statistics() { return users.statistics(); }
}
