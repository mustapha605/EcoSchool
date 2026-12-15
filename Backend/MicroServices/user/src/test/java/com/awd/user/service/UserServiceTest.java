package com.awd.user.service;

import com.awd.user.dto.UserRequest;
import com.awd.user.entity.UserProfile;
import com.awd.user.entity.UserRole;
import com.awd.user.event.UserEventPublisher;
import com.awd.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserServiceTest {
    @Test void provisionsProfileFromJwtAndPublishesCreatedEvent() {
        UserRepository repository = mock(UserRepository.class);
        UserEventPublisher publisher = mock(UserEventPublisher.class);
        when(repository.findByKeycloakId("kc-1")).thenReturn(Optional.empty());
        when(repository.save(any(UserProfile.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Jwt jwt = new Jwt("token", Instant.now(), Instant.now().plusSeconds(60), Map.of("alg", "none"), Map.of("sub", "kc-1", "email", "pupil@example.test", "given_name", "Ada", "family_name", "Lovelace", "realm_access", Map.of("roles", java.util.List.of("PUPIL"))));

        var response = new UserService(repository, publisher).getOrProvision(jwt);

        assertThat(response.email()).isEqualTo("pupil@example.test");
        assertThat(response.role()).isEqualTo(UserRole.PUPIL);
        verify(publisher).publish(eq("user.created"), any(UserProfile.class));
    }

    @Test void updatesOwnProfile() {
        UserRepository repository = mock(UserRepository.class);
        UserEventPublisher publisher = mock(UserEventPublisher.class);
        UserProfile profile = new UserProfile("kc-1", "Old", "Name", "old@example.test", UserRole.PUPIL);
        when(repository.findByKeycloakId("kc-1")).thenReturn(Optional.of(profile));
        when(repository.existsByEmailIgnoreCaseAndIdNot(anyString(), any())).thenReturn(false);
        Jwt jwt = new Jwt("token", Instant.now(), Instant.now().plusSeconds(60), Map.of("alg", "none"), Map.of("sub", "kc-1"));

        var response = new UserService(repository, publisher).updateCurrent(jwt, new UserRequest("New", "Name", "new@example.test", 1L, 2L, null));

        assertThat(response.firstName()).isEqualTo("New");
        assertThat(response.email()).isEqualTo("new@example.test");
        assertThat(response.classId()).isEqualTo(2L);
    }
}
