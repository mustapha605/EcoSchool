package com.awd.schoolclass.controller;

import com.awd.schoolclass.entity.School;
import com.awd.schoolclass.entity.SchoolClass;
import com.awd.schoolclass.entity.Pupil;
import com.awd.schoolclass.dto.PupilRequest;
import com.awd.schoolclass.dto.CreateSchoolRequest;
import com.awd.schoolclass.dto.CreateClassRequest;
import com.awd.schoolclass.repository.SchoolClassRepository;
import com.awd.schoolclass.repository.SchoolRepository;
import com.awd.schoolclass.service.SchoolClassCommunicationService;
import com.awd.schoolclass.dto.AssignTeacherRequest;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Tag(name = "School & Class", description = "Endpoints for managing schools and classrooms")
public class SchoolClassController {

    private final SchoolRepository schoolRepository;
    private final SchoolClassRepository classRepository;
    private final SchoolClassCommunicationService communicationService;

    public SchoolClassController(SchoolRepository schoolRepository, SchoolClassRepository classRepository,
                                 SchoolClassCommunicationService communicationService) {
        this.schoolRepository = schoolRepository;
        this.classRepository = classRepository;
        this.communicationService = communicationService;
    }

    @GetMapping({"/schools/hello", "/school-class/hello"})
    @Operation(summary = "Hello endpoint (Atelier Eureka/Observabilite)")
    public ResponseEntity<Map<String, String>> hello() {
        return ResponseEntity.ok(Map.of("message", "hello I'm microservice school-class"));
    }

    @GetMapping("/schools")
    @Operation(summary = "List all registered schools")
    public List<School> getSchools() {
        return schoolRepository.findAll();
    }

    @PostMapping("/schools")
    @Operation(summary = "Register a new school")
    public ResponseEntity<School> createSchool(@Valid @RequestBody CreateSchoolRequest request) {
        School school = new School();
        school.setName(request.name().trim());
        school.setCity(request.city());
        school.setPostalCode(request.postalCode());
        school.setCountry(request.country());
        school.setPrincipalEmail(request.principalEmail());
        return ResponseEntity.status(HttpStatus.CREATED).body(schoolRepository.save(school));
    }

    @PostMapping("/schools/{schoolId}/classes")
    @Operation(summary = "Create a classroom for a school")
    public ResponseEntity<SchoolClass> createClass(@PathVariable Long schoolId,
                                                   @Valid @RequestBody CreateClassRequest request) {
        School school = schoolRepository.findById(schoolId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "School " + schoolId + " was not found"));

        SchoolClass schoolClass = new SchoolClass(
                request.name().trim(), request.gradeLevel().trim(), request.academicYear().trim(), school);
        return ResponseEntity.status(HttpStatus.CREATED).body(classRepository.save(schoolClass));
    }

    @GetMapping("/classes")
    @Operation(summary = "List classes (optional filter by schoolId)")
    public List<SchoolClass> getClasses(@RequestParam(required = false) Long schoolId) {
        if (schoolId != null) {
            return classRepository.findBySchoolId(schoolId);
        }
        return classRepository.findAll();
    }

    @GetMapping("/classes/{id}")
    @Operation(summary = "Get classroom details by ID (Used synchronously by other services via OpenFeign)")
    public ResponseEntity<SchoolClass> getClassById(@PathVariable Long id) {
        return classRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/classes/{id}/teacher")
    @Operation(summary = "Assign a teacher after synchronous validation with user-service")
    public SchoolClass assignTeacher(@PathVariable Long id,
                                     @Valid @RequestBody AssignTeacherRequest request,
                                     @Parameter(hidden = true)
                                     @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        return communicationService.assignTeacher(id, request.teacherId(), authorization);
    }

    @PostMapping("/classes/{id}/pupils")
    @Operation(summary = "Enroll a pupil and publish an asynchronous notification event")
    public ResponseEntity<Pupil> enrollPupil(@PathVariable Long id, @Valid @RequestBody PupilRequest request) {
        Pupil pupil = communicationService.enrollPupil(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(pupil);
    }
}
