package com.awd.schoolclass.controller;

import com.awd.schoolclass.dto.ClassRequest;
import com.awd.schoolclass.dto.AssignTeacherRequest;
import com.awd.schoolclass.dto.ClassResponse;
import com.awd.schoolclass.dto.PupilRequest;
import com.awd.schoolclass.dto.PupilResponse;
import com.awd.schoolclass.dto.SchoolRequest;
import com.awd.schoolclass.dto.SchoolResponse;
import com.awd.schoolclass.service.SchoolClassService;
import com.awd.schoolclass.service.SchoolService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Validated
@Tag(name = "School & Class", description = "Endpoints for managing schools, classes, and pupils")
public class SchoolClassController {

    private final SchoolService schoolService;
    private final SchoolClassService schoolClassService;

    public SchoolClassController(SchoolService schoolService, SchoolClassService schoolClassService) {
        this.schoolService = schoolService;
        this.schoolClassService = schoolClassService;
    }

    @GetMapping({"/schools/hello", "/school-class/hello"})
    @Operation(summary = "Hello endpoint used by the Eureka workshop")
    public ResponseEntity<Map<String, String>> hello() {
        return ResponseEntity.ok(Map.of("message", "hello I'm microservice school-class"));
    }

    @GetMapping("/schools")
    @Operation(summary = "List schools with pagination")
    public Page<SchoolResponse> getSchools(Pageable pageable) {
        return schoolService.getSchools(pageable);
    }

    @PostMapping("/schools")
    @Operation(summary = "Register a school")
    public ResponseEntity<SchoolResponse> createSchool(@Valid @RequestBody SchoolRequest request) {
        SchoolResponse created = schoolService.createSchool(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/schools/{id}")
    @Operation(summary = "Get school details by ID")
    public SchoolResponse getSchool(@PathVariable @Positive Long id) {
        return schoolService.getSchool(id);
    }

    @GetMapping("/classes")
    @Operation(summary = "List classes, optionally filtered by schoolId")
    public List<ClassResponse> getClasses(@RequestParam(required = false) @Positive Long schoolId) {
        return schoolClassService.getClasses(schoolId);
    }

    @PostMapping("/classes")
    @Operation(summary = "Create a class for an existing school")
    public ResponseEntity<ClassResponse> createClass(@Valid @RequestBody ClassRequest request) {
        ClassResponse created = schoolClassService.createClass(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/classes/{id}")
    @Operation(summary = "Get class details by ID for synchronous calls from other services")
    public ClassResponse getClassById(@PathVariable @Positive Long id) {
        return schoolClassService.getClassById(id);
    }

    @PutMapping("/classes/{id}/teacher")
    @Operation(summary = "Assign a Keycloak teacher to a class")
    public ClassResponse assignTeacher(@PathVariable @Positive Long id,
                                       @Valid @RequestBody AssignTeacherRequest request,
                                       // Keycloak token of the caller, forwarded to user-service
                                       @io.swagger.v3.oas.annotations.Parameter(hidden = true)
                                       @RequestHeader(value = org.springframework.http.HttpHeaders.AUTHORIZATION,
                                               required = false) String authorization) {
        return schoolClassService.assignTeacher(id, request.teacherId(), authorization);
    }

    @PostMapping("/classes/{id}/pupils")
    @Operation(summary = "Enroll a pupil in a class")
    public ResponseEntity<PupilResponse> enrollPupil(@PathVariable @Positive Long id,
                                                      @Valid @RequestBody PupilRequest request) {
        PupilResponse created = schoolClassService.enrollPupil(id, request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/pupils/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/pupils/{id}")
    @Operation(summary = "Get pupil details for synchronous calls from other services")
    public PupilResponse getPupil(@PathVariable @Positive Long id) {
        return schoolClassService.getPupil(id);
    }
}
