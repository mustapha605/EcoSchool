package com.awd.user.service;

import com.awd.user.dto.*;
import com.awd.user.entity.UserProfile;
import com.awd.user.entity.UserRole;
import com.awd.user.event.UserEventPublisher;
import com.awd.user.exception.ConflictException;
import com.awd.user.exception.ResourceNotFoundException;
import com.awd.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Collection;
import java.util.Locale;

@Service
public class UserService {
    private final UserRepository repository;
    private final UserEventPublisher eventPublisher;
    public UserService(UserRepository repository, UserEventPublisher eventPublisher) { this.repository = repository; this.eventPublisher = eventPublisher; }

    @Transactional(readOnly = true) public Page<UserResponse> getUsers(UserRole role, Long schoolId, Long classId, Pageable pageable) { return repository.search(role, schoolId, classId, pageable).map(this::toResponse); }
    @Transactional(readOnly = true) public UserResponse getUser(Long id) { return toResponse(find(id)); }
    @Transactional public UserResponse getOrProvision(Jwt jwt) {
        return repository.findByKeycloakId(jwt.getSubject()).map(this::toResponse).orElseGet(() -> {
            String username = value(jwt, "preferred_username", jwt.getSubject());
            String email = value(jwt, "email", username + "@keycloak.local").toLowerCase(Locale.ROOT);
            UserProfile created = repository.save(new UserProfile(jwt.getSubject(), value(jwt, "given_name", username), value(jwt, "family_name", ""), email, roleFrom(jwt)));
            eventPublisher.publish("user.created", created);
            return toResponse(created);
        });
    }
    @Transactional public UserResponse updateCurrent(Jwt jwt, UserRequest request) { return update(repository.findByKeycloakId(jwt.getSubject()).orElseThrow(() -> new ResourceNotFoundException("Profile was not found")), request); }
    @Transactional public UserResponse update(Long id, UserRequest request) { return update(find(id), request); }
    @Transactional public UserResponse changeStatus(Long id, boolean active) {
        UserProfile user = find(id); boolean wasActive = user.isActive(); user.setActive(active);
        if (wasActive && !active) eventPublisher.publish("user.deactivated", user);
        return toResponse(user);
    }
    @Transactional public void delete(Long id) { repository.delete(find(id)); }
    @Transactional(readOnly = true) public UserStatisticsResponse statistics() { return new UserStatisticsResponse(repository.count(), repository.countByRole(UserRole.ADMIN), repository.countByRole(UserRole.TEACHER), repository.countByRole(UserRole.PUPIL)); }
    @Transactional(readOnly = true) public boolean isOwner(Long id, String keycloakId) { return repository.findById(id).map(user -> user.getKeycloakId().equals(keycloakId)).orElse(false); }

    private UserResponse update(UserProfile user, UserRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (repository.existsByEmailIgnoreCaseAndIdNot(email, user.getId())) throw new ConflictException("A profile with this email already exists");
        user.setFirstName(request.firstName().trim()); user.setLastName(request.lastName().trim()); user.setEmail(email);
        user.setSchoolId(request.schoolId()); user.setClassId(request.classId()); user.setAvatarUrl(blankToNull(request.avatarUrl()));
        return toResponse(user);
    }
    private UserProfile find(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User " + id + " was not found")); }
    private UserResponse toResponse(UserProfile u) { return new UserResponse(u.getId(), u.getKeycloakId(), u.getFirstName(), u.getLastName(), u.getEmail(), u.getRole(), u.getSchoolId(), u.getClassId(), u.getAvatarUrl(), u.isActive(), u.getCreatedAt()); }
    private static String value(Jwt jwt, String claim, String fallback) { String value = jwt.getClaimAsString(claim); return value == null || value.isBlank() ? fallback : value.trim(); }
    private static String blankToNull(String value) { return value == null || value.isBlank() ? null : value.trim(); }
    private static UserRole roleFrom(Jwt jwt) {
        Object access = jwt.getClaim("realm_access");
        if (access instanceof java.util.Map<?, ?> map && map.get("roles") instanceof Collection<?> roles) {
            if (roles.contains("ADMIN")) return UserRole.ADMIN; if (roles.contains("TEACHER")) return UserRole.TEACHER;
        }
        return UserRole.PUPIL;
    }
}
