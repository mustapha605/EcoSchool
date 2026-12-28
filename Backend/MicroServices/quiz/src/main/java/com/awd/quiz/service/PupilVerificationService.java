package com.awd.quiz.service;

import com.awd.quiz.client.SchoolClassClient;
import com.awd.quiz.dto.PupilClientResponse;
import com.awd.quiz.exception.ConflictException;
import com.awd.quiz.exception.ResourceNotFoundException;
import com.awd.quiz.exception.ServiceUnavailableException;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.stereotype.Service;

/**
 * Verifies a pupil synchronously against school-class-service with a Resilience4j circuit breaker.
 * 404 (unknown pupil) is preserved and does not trip the circuit breaker.
 */
@Service
public class PupilVerificationService {

    public static final String CIRCUIT_BREAKER_NAME = "schoolClassService";
    private static final Logger log = LoggerFactory.getLogger(PupilVerificationService.class);

    private final SchoolClassClient schoolClassClient;
    private final CircuitBreakerFactory<?, ?> circuitBreakerFactory;

    public PupilVerificationService(SchoolClassClient schoolClassClient,
                                    CircuitBreakerFactory<?, ?> circuitBreakerFactory) {
        this.schoolClassClient = schoolClassClient;
        this.circuitBreakerFactory = circuitBreakerFactory;
    }

    public PupilClientResponse getActivePupil(Long pupilId) {
        PupilClientResponse pupil = circuitBreakerFactory.create(CIRCUIT_BREAKER_NAME).run(
                () -> fetchPupil(pupilId),
                throwable -> handleFallback(pupilId, throwable)
        );

        if (pupil == null) {
            throw new ResourceNotFoundException("Pupil", pupilId);
        }
        if (!pupil.active()) {
            throw new ConflictException("Pupil with id " + pupilId + " is inactive");
        }
        return pupil;
    }

    private PupilClientResponse fetchPupil(Long pupilId) {
        try {
            return schoolClassClient.getPupil(pupilId);
        } catch (FeignException.NotFound ex) {
            throw new ResourceNotFoundException("Pupil", pupilId);
        }
    }

    private PupilClientResponse handleFallback(Long pupilId, Throwable throwable) {
        if (throwable instanceof ResourceNotFoundException notFound) {
            throw notFound;
        }
        if (throwable instanceof FeignException.NotFound) {
            throw new ResourceNotFoundException("Pupil", pupilId);
        }
        log.warn("Call to school-class-service for pupil {} failed: {}", pupilId, throwable.toString());
        throw new ServiceUnavailableException("school-class-service is unavailable", throwable);
    }
}
