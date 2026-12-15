package com.awd.user.event;
import com.awd.user.entity.UserRole;
import java.time.Instant;
public record UserEvent(String type, Long userId, String keycloakId, String email, UserRole role, Instant occurredAt) { }
