package com.awd.schoolclass.client;

/**
 * Copy of the profile returned by user-service (GET /api/users/{id}, com.awd.user.dto.UserResponse).
 * Only the fields used by school-class are declared: the other ones (schoolId, avatarUrl, createdAt...)
 * are ignored by Jackson.
 *
 * - id: local id of the profile in user-service (the value sent as teacherId)
 * - role: ONE role, "ADMIN", "TEACHER" or "PUPIL" (taken from the Keycloak realm roles by user-service)
 */
public record UserResponse(
        Long id,
        String keycloakId,
        String firstName,
        String lastName,
        String email,
        String role,
        boolean active
) {
}
