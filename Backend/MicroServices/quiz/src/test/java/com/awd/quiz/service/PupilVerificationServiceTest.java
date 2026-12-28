package com.awd.quiz.service;

import com.awd.quiz.client.SchoolClassClient;
import com.awd.quiz.dto.PupilClientResponse;
import com.awd.quiz.exception.ConflictException;
import com.awd.quiz.exception.ResourceNotFoundException;
import com.awd.quiz.exception.ServiceUnavailableException;
import feign.FeignException;
import feign.Request;
import feign.RequestTemplate;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import io.github.resilience4j.timelimiter.TimeLimiterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JCircuitBreakerFactory;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PupilVerificationServiceTest {

    @Mock
    private SchoolClassClient schoolClassClient;

    private CircuitBreakerRegistry circuitBreakerRegistry;
    private PupilVerificationService service;

    @BeforeEach
    void setUp() {
        CircuitBreakerConfig cbConfig = CircuitBreakerConfig.custom()
                .slidingWindowSize(4)
                .minimumNumberOfCalls(4)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofSeconds(10))
                .ignoreExceptions(ResourceNotFoundException.class, FeignException.NotFound.class)
                .build();
        TimeLimiterConfig tlConfig = TimeLimiterConfig.custom()
                .timeoutDuration(Duration.ofSeconds(2))
                .build();
        circuitBreakerRegistry = CircuitBreakerRegistry.of(cbConfig);
        TimeLimiterRegistry timeLimiterRegistry = TimeLimiterRegistry.of(tlConfig);

        Resilience4JCircuitBreakerFactory factory =
                new Resilience4JCircuitBreakerFactory(circuitBreakerRegistry, timeLimiterRegistry, null);
        service = new PupilVerificationService(schoolClassClient, factory);
    }

    @Test
    void getActivePupil_whenActive_returnsPupil() {
        PupilClientResponse pupil = new PupilClientResponse(12L, "Ali", "Said", "ali@eco.school", 3L, true);
        when(schoolClassClient.getPupil(12L)).thenReturn(pupil);

        PupilClientResponse result = service.getActivePupil(12L);

        assertThat(result).isEqualTo(pupil);
    }

    @Test
    void getActivePupil_whenInactive_throwsConflictException() {
        PupilClientResponse pupil = new PupilClientResponse(12L, "Ali", "Said", "ali@eco.school", 3L, false);
        when(schoolClassClient.getPupil(12L)).thenReturn(pupil);

        assertThatThrownBy(() -> service.getActivePupil(12L))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void getActivePupil_whenNotFound_throwsNotFoundWithoutOpeningCircuit() {
        when(schoolClassClient.getPupil(99L)).thenThrow(notFoundException(99L));

        for (int i = 0; i < 6; i++) {
            assertThatThrownBy(() -> service.getActivePupil(99L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        CircuitBreaker cb = circuitBreakerRegistry.circuitBreaker(PupilVerificationService.CIRCUIT_BREAKER_NAME);
        assertThat(cb.getState()).isEqualTo(CircuitBreaker.State.CLOSED);
    }

    @Test
    void getActivePupil_whenRepeatedFailures_opensCircuitAndReturnsServiceUnavailable() {
        when(schoolClassClient.getPupil(12L)).thenThrow(new RuntimeException("Connection timed out"));

        for (int i = 0; i < 4; i++) {
            assertThatThrownBy(() -> service.getActivePupil(12L))
                    .isInstanceOf(ServiceUnavailableException.class);
        }

        CircuitBreaker cb = circuitBreakerRegistry.circuitBreaker(PupilVerificationService.CIRCUIT_BREAKER_NAME);
        assertThat(cb.getState()).isEqualTo(CircuitBreaker.State.OPEN);

        // Next call short-circuits without hitting the Feign client
        assertThatThrownBy(() -> service.getActivePupil(12L))
                .isInstanceOf(ServiceUnavailableException.class);
        verify(schoolClassClient, times(4)).getPupil(12L);
    }

    private FeignException.NotFound notFoundException(Long id) {
        Request request = Request.create(
                Request.HttpMethod.GET,
                "/api/pupils/" + id,
                Map.of(),
                null,
                StandardCharsets.UTF_8,
                new RequestTemplate()
        );
        return new FeignException.NotFound("Not found", request, null, Map.of());
    }
}
