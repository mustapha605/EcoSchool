package com.awd.schoolclass.service;

import com.awd.schoolclass.dto.ClassRequest;
import com.awd.schoolclass.dto.ClassResponse;
import com.awd.schoolclass.dto.PupilRequest;
import com.awd.schoolclass.dto.PupilResponse;
import com.awd.schoolclass.client.UserClient;
import com.awd.schoolclass.client.UserResponse;
import com.awd.schoolclass.event.PupilEnrolledEvent;
import com.awd.schoolclass.entity.Pupil;
import com.awd.schoolclass.entity.School;
import com.awd.schoolclass.entity.SchoolClass;
import com.awd.schoolclass.exception.ConflictException;
import com.awd.schoolclass.exception.ResourceNotFoundException;
import com.awd.schoolclass.exception.ServiceUnavailableException;
import com.awd.schoolclass.repository.PupilRepository;
import com.awd.schoolclass.repository.SchoolClassRepository;
import com.awd.schoolclass.repository.SchoolRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
public class SchoolClassService {

    private static final Logger log = LoggerFactory.getLogger(SchoolClassService.class);

    private final SchoolClassRepository schoolClassRepository;
    private final SchoolRepository schoolRepository;
    private final PupilRepository pupilRepository;
    private final UserClient userClient;
    private final CircuitBreakerFactory<?, ?> circuitBreakerFactory;
    private final RabbitTemplate rabbitTemplate;

    public SchoolClassService(SchoolClassRepository schoolClassRepository,
                              SchoolRepository schoolRepository,
                              PupilRepository pupilRepository,
                              UserClient userClient,
                              CircuitBreakerFactory<?, ?> circuitBreakerFactory,
                              RabbitTemplate rabbitTemplate) {
        this.schoolClassRepository = schoolClassRepository;
        this.schoolRepository = schoolRepository;
        this.pupilRepository = pupilRepository;
        this.userClient = userClient;
        this.circuitBreakerFactory = circuitBreakerFactory;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Transactional(readOnly = true)
    public List<ClassResponse> getClasses(Long schoolId) {
        List<SchoolClass> classes = schoolId == null
                ? schoolClassRepository.findAll()
                : schoolClassRepository.findBySchoolId(schoolId);
        return classes.stream().map(this::toResponse).toList();
    }

    @Transactional
    public ClassResponse createClass(ClassRequest request) {
        School school = schoolRepository.findById(request.schoolId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "School " + request.schoolId() + " was not found"));
        SchoolClass schoolClass = new SchoolClass(request.name().trim(), request.gradeLevel().trim(),
                request.academicYear().trim(), school);
        return toResponse(schoolClassRepository.save(schoolClass));
    }

    @Transactional(readOnly = true)
    public ClassResponse getClassById(Long id) {
        return schoolClassRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Class " + id + " was not found"));
    }

    @Transactional
    public PupilResponse enrollPupil(Long classId, PupilRequest request) {
        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Class " + classId + " was not found"));
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (pupilRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("A pupil with this email already exists");
        }

        Pupil pupil = new Pupil(request.firstName().trim(), request.lastName().trim(), email, schoolClass);
        Pupil saved = pupilRepository.save(pupil);
        PupilResponse response = toResponse(saved);
        SchoolClass enrolledClass = saved.getSchoolClass();
        String pupilName = saved.getFirstName() + " " + saved.getLastName();
        PupilEnrolledEvent event = new PupilEnrolledEvent("PUPIL_ENROLLED", saved.getId(), pupilName,
                saved.getEmail(), enrolledClass.getId(), enrolledClass.getName(), enrolledClass.getTeacherId(),
                enrolledClass.getTeacherEmail(), java.time.Instant.now());
        rabbitTemplate.convertAndSend("eco.events", "school.pupil.enrolled", event);
        return response;
    }

    @Transactional
    public ClassResponse assignTeacher(Long classId, String teacherId, String authorization) {
        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Class " + classId + " was not found"));
        // user-service identifies a profile by its numeric local id (GET /api/users/{id})
        if (!teacherId.trim().matches("\\d+")) {
            throw new IllegalArgumentException(
                    "teacherId must be the numeric id of the profile in user-service, got: " + teacherId);
        }
        UserResponse user;
        try {
            user = circuitBreakerFactory.create("user-service").run(() -> userClient.getUser(authorization, teacherId),
                    failure -> {
                        log.error("Synchronous user-service lookup failed for teacher {}: {}",
                                teacherId, failure.toString());
                        throw translateUserServiceError(teacherId, failure);
                    });
        } catch (FeignException exception) {
            throw translateUserServiceError(teacherId, exception);
        }
        // user-service returns ONE role ("ADMIN", "TEACHER" or "PUPIL"), not a list
        if (!"TEACHER".equalsIgnoreCase(user.role())) {
            throw new IllegalArgumentException("User " + teacherId + " is not a TEACHER (role: " + user.role() + ")");
        }
        if (!user.active()) {
            throw new IllegalArgumentException("User " + teacherId + " is deactivated");
        }
        schoolClass.setTeacherId(String.valueOf(user.id()));
        schoolClass.setTeacherEmail(user.email());
        return toResponse(schoolClass);
    }

    /**
     * Translates a failed call to user-service: 404 = unknown user, 401/403 = the Keycloak token
     * was refused (not a service outage), anything else (service down, timeout, circuit open) = 503.
     * With spring.cloud.openfeign.circuitbreaker.enabled=true the Feign client is already wrapped in a
     * circuit breaker without fallback: the FeignException arrives wrapped (NoFallbackAvailableException),
     * so it is searched in the whole cause chain.
     */
    private RuntimeException translateUserServiceError(String teacherId, Throwable failure) {
        FeignException feign = findFeignException(failure);
        if (feign != null) {
            switch (feign.status()) {
                case 404:
                    return new ResourceNotFoundException("User " + teacherId + " was not found");
                case 401:
                    return new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                            "User service rejected the Keycloak token", failure);
                case 403:
                    return new ResponseStatusException(HttpStatus.FORBIDDEN,
                            "The Keycloak token is not allowed to validate this user", failure);
                default:
                    break;
            }
        }
        return new ServiceUnavailableException("User service is unavailable", failure);
    }

    private static FeignException findFeignException(Throwable error) {
        Throwable current = error;
        while (current != null) {
            if (current instanceof FeignException feign) {
                return feign;
            }
            current = current.getCause() == current ? null : current.getCause();
        }
        return null;
    }

    @Transactional(readOnly = true)
    public PupilResponse getPupil(Long id) {
        return pupilRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Pupil " + id + " was not found"));
    }

    private ClassResponse toResponse(SchoolClass schoolClass) {
        return new ClassResponse(schoolClass.getId(), schoolClass.getName(), schoolClass.getGradeLevel(),
                schoolClass.getAcademicYear(), schoolClass.getSchool().getId(), schoolClass.getTeacherId(),
                schoolClass.getTeacherEmail(), schoolClass.getPupils().size());
    }

    private PupilResponse toResponse(Pupil pupil) {
        return new PupilResponse(pupil.getId(), pupil.getFirstName(), pupil.getLastName(), pupil.getEmail(),
                pupil.getSchoolClass().getId(), pupil.isActive());
    }
}
