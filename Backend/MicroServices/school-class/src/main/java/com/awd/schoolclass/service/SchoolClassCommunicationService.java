package com.awd.schoolclass.service;

import com.awd.schoolclass.client.UserClient;
import com.awd.schoolclass.client.UserResponse;
import com.awd.schoolclass.dto.PupilRequest;
import com.awd.schoolclass.entity.Pupil;
import com.awd.schoolclass.entity.SchoolClass;
import com.awd.schoolclass.event.PupilEnrolledEvent;
import com.awd.schoolclass.repository.PupilRepository;
import com.awd.schoolclass.repository.SchoolClassRepository;
import feign.FeignException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

@Service
public class SchoolClassCommunicationService {
    private static final Logger log = LoggerFactory.getLogger(SchoolClassCommunicationService.class);
    private final SchoolClassRepository schoolClassRepository;
    private final PupilRepository pupilRepository;
    private final UserClient userClient;
    private final CircuitBreakerFactory<?, ?> circuitBreakerFactory;
    private final RabbitTemplate rabbitTemplate;

    public SchoolClassCommunicationService(SchoolClassRepository schoolClassRepository,
                                           PupilRepository pupilRepository,
                                           UserClient userClient,
                                           CircuitBreakerFactory<?, ?> circuitBreakerFactory,
                                           RabbitTemplate rabbitTemplate) {
        this.schoolClassRepository = schoolClassRepository;
        this.pupilRepository = pupilRepository;
        this.userClient = userClient;
        this.circuitBreakerFactory = circuitBreakerFactory;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Transactional
    public SchoolClass assignTeacher(Long classId, String teacherId, String authorization) {
        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Class " + classId + " was not found"));

        if (authorization == null || authorization.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "A Keycloak Bearer token is required to validate the teacher");
        }

        UserResponse user = circuitBreakerFactory.create("user-service").run(
                () -> userClient.getUser(authorization, teacherId),
                failure -> {
                    log.error("Synchronous user-service lookup failed for teacher {}: {}",
                            teacherId, failure.toString());
                    if (failure instanceof FeignException feign && feign.status() == 404) {
                        throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                                "User " + teacherId + " was not found", failure);
                    }
                    if (failure instanceof FeignException feign && feign.status() == 401) {
                        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                                "User service rejected the Keycloak token", failure);
                    }
                    if (failure instanceof FeignException feign && feign.status() == 403) {
                        throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                                "The Keycloak token is not allowed to validate this user", failure);
                    }
                    throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                            "User service is unavailable", failure);
                });

        if (user.roles() == null || !user.roles().contains("TEACHER")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "User " + teacherId + " is not a TEACHER");
        }

        schoolClass.setTeacherId(user.id());
        schoolClass.setTeacherEmail(user.email());
        return schoolClass;
    }

    @Transactional
    public Pupil enrollPupil(Long classId, PupilRequest request) {
        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Class " + classId + " was not found"));

        Pupil pupil = pupilRepository.save(new Pupil(
                request.firstName().trim(), request.lastName().trim(), request.email().trim(), schoolClass));

        PupilEnrolledEvent event = new PupilEnrolledEvent(
                "PUPIL_ENROLLED",
                pupil.getId(),
                pupil.getFirstName() + " " + pupil.getLastName(),
                pupil.getEmail(),
                schoolClass.getId(),
                schoolClass.getName(),
                schoolClass.getTeacherId(),
                schoolClass.getTeacherEmail(),
                Instant.now());
        rabbitTemplate.convertAndSend("eco.events", "school.pupil.enrolled", event);
        return pupil;
    }
}
