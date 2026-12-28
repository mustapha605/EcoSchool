package com.awd.user.dto;
import com.awd.user.entity.UserRole;
import java.time.Instant;
public record UserResponse(Long id, String keycloakId, String firstName, String lastName, String email, UserRole role,
                           Long schoolId, Long classId, String avatarUrl, boolean active, Instant createdAt) { }
