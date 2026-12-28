package com.awd.schoolclass.service;

import com.awd.schoolclass.client.UserClient;
import com.awd.schoolclass.client.UserResponse;
import com.awd.schoolclass.dto.ClassResponse;
import com.awd.schoolclass.entity.School;
import com.awd.schoolclass.entity.SchoolClass;
import com.awd.schoolclass.repository.PupilRepository;
import com.awd.schoolclass.repository.SchoolClassRepository;
import com.awd.schoolclass.repository.SchoolRepository;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.FeignException;
import feign.Request;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.cloud.client.circuitbreaker.NoFallbackAvailableException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Contract between school-class and user-service when a teacher is assigned to a class
 * (school-class calls GET /api/users/{id} of user-service with OpenFeign).
 */
class SchoolClassServiceAssignTeacherTest {

    /** Exact JSON returned by user-service (com.awd.user.dto.UserResponse). */
    private static final String USER_SERVICE_TEACHER_JSON = """
            {"id":1,"keycloakId":"6f1c2a9e-1b2c-4d5e-8f90-123456789abc","firstName":"Amal","lastName":"Prof",
             "email":"amal.prof@ecoschool.tn","role":"TEACHER","schoolId":null,"classId":null,
             "avatarUrl":null,"active":true,"createdAt":"2026-12-28T10:00:00Z"}
            """;

    private static final String TOKEN = "Bearer test-token";

    private SchoolClassRepository schoolClassRepository;
    private UserClient userClient;
    private SchoolClassService service;

    @BeforeEach
    void setUp() {
        schoolClassRepository = mock(SchoolClassRepository.class);
        userClient = mock(UserClient.class);
        @SuppressWarnings("unchecked")
        CircuitBreakerFactory<Object, ?> factory = mock(CircuitBreakerFactory.class);
        when(factory.create("user-service")).thenReturn(new PassThroughCircuitBreaker());
        service = new SchoolClassService(schoolClassRepository, mock(SchoolRepository.class),
                mock(PupilRepository.class), userClient, factory, mock(RabbitTemplate.class));

        School school = new School("Ecole Verte", "Tunis", "1000", "dir@ecole.tn");
        school.setId(1L);
        SchoolClass schoolClass = new SchoolClass("6A", "6", "2026-2027", school);
        schoolClass.setId(10L);
        when(schoolClassRepository.findById(10L)).thenReturn(Optional.of(schoolClass));
    }

    @Test
    void userServiceJsonIsReadWithItsRealFields() throws Exception {
        UserResponse user = new ObjectMapper()
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                .readValue(USER_SERVICE_TEACHER_JSON, UserResponse.class);

        assertThat(user.id()).isEqualTo(1L);
        assertThat(user.role()).isEqualTo("TEACHER");
        assertThat(user.email()).isEqualTo("amal.prof@ecoschool.tn");
        assertThat(user.active()).isTrue();
    }

    @Test
    void activeTeacherIsAssigned() {
        when(userClient.getUser(TOKEN, "1")).thenReturn(user("TEACHER", true));

        ClassResponse response = service.assignTeacher(10L, "1", TOKEN);

        assertThat(response.teacherId()).isEqualTo("1");
        assertThat(response.teacherEmail()).isEqualTo("amal.prof@ecoschool.tn");
    }

    @Test
    void pupilCannotBeAssignedAsTeacher() {
        when(userClient.getUser(TOKEN, "1")).thenReturn(user("PUPIL", true));

        assertThatThrownBy(() -> service.assignTeacher(10L, "1", TOKEN))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("is not a TEACHER");
    }

    @Test
    void deactivatedTeacherIsRefused() {
        when(userClient.getUser(TOKEN, "1")).thenReturn(user("TEACHER", false));

        assertThatThrownBy(() -> service.assignTeacher(10L, "1", TOKEN))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("deactivated");
    }

    @Test
    void nonNumericTeacherIdIsRefusedWithoutCallingUserService() {
        assertThatThrownBy(() -> service.assignTeacher(10L, "t1", TOKEN))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("numeric id");
        verify(userClient, never()).getUser(anyString(), anyString());
    }

    @Test
    void refusedTokenWrappedByTheFeignCircuitBreakerGives401() {
        // spring.cloud.openfeign.circuitbreaker.enabled=true wraps the FeignException
        FeignException unauthorized = FeignException.errorStatus("UserClient#getUser(String)",
                feign.Response.builder().status(401).reason("Unauthorized")
                        .request(Request.create(Request.HttpMethod.GET, "/api/users/1", new HashMap<>(),
                                null, StandardCharsets.UTF_8, null))
                        .build());
        when(userClient.getUser(TOKEN, "1")).thenThrow(new NoFallbackAvailableException("No fallback", unauthorized));

        assertThatThrownBy(() -> service.assignTeacher(10L, "1", TOKEN))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.UNAUTHORIZED));
    }

    private static UserResponse user(String role, boolean active) {
        return new UserResponse(1L, "6f1c2a9e-1b2c-4d5e-8f90-123456789abc", "Amal", "Prof",
                "amal.prof@ecoschool.tn", role, active);
    }

    /** Runs the call directly and calls the fallback on failure, like a closed circuit breaker. */
    private static final class PassThroughCircuitBreaker implements CircuitBreaker {
        @Override
        public <T> T run(Supplier<T> toRun, Function<Throwable, T> fallback) {
            try {
                return toRun.get();
            } catch (Throwable failure) {
                return fallback.apply(failure);
            }
        }
    }
}
