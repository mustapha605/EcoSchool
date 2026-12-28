package com.awd.quiz.controller;

import com.awd.quiz.dto.QuizRequest;
import com.awd.quiz.dto.QuizResponse;
import com.awd.quiz.dto.QuizSubmitRequest;
import com.awd.quiz.dto.QuizSubmitResponse;
import com.awd.quiz.service.QuizAttemptService;
import com.awd.quiz.service.QuizService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/quizzes")
@Tag(name = "Quizzes", description = "Endpoints for educational eco-quizzes")
public class QuizController {

    private final QuizService quizService;
    private final QuizAttemptService quizAttemptService;

    public QuizController(QuizService quizService, QuizAttemptService quizAttemptService) {
        this.quizService = quizService;
        this.quizAttemptService = quizAttemptService;
    }

    @GetMapping("/hello")
    @Operation(summary = "Hello endpoint (Atelier Eureka/Observabilite)")
    public ResponseEntity<java.util.Map<String, String>> hello() {
        return ResponseEntity.ok(java.util.Map.of("message", "hello I'm microservice quiz"));
    }

    @GetMapping
    @Operation(summary = "List all quizzes")
    @ApiResponse(responseCode = "200", description = "List of quizzes")
    public List<QuizResponse> findAll() {
        return quizService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a quiz by id")
    @ApiResponse(responseCode = "200", description = "Quiz found")
    @ApiResponse(responseCode = "404", description = "Quiz not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public QuizResponse findById(@Parameter(description = "Quiz id", example = "1") @PathVariable Long id) {
        return quizService.findById(id);
    }

    @PostMapping
    @Operation(summary = "Create a quiz", description = "Questions are optional and created together with the quiz.")
    @ApiResponse(responseCode = "201", description = "Quiz created")
    @ApiResponse(responseCode = "400", description = "Invalid input",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<QuizResponse> create(@Valid @RequestBody QuizRequest request) {
        QuizResponse created = quizService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a quiz")
    @ApiResponse(responseCode = "200", description = "Quiz updated")
    @ApiResponse(responseCode = "400", description = "Invalid input",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Quiz not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public QuizResponse update(@Parameter(description = "Quiz id", example = "1") @PathVariable Long id,
                               @Valid @RequestBody QuizRequest request) {
        return quizService.update(id, request);
    }

    @PostMapping("/{id}/submit")
    @Operation(summary = "Submit answers for a quiz",
            description = "Verifies the pupil via school-class-service, grades answers, stores the attempt and emits quiz.passed if passed.")
    @ApiResponse(responseCode = "201", description = "Attempt recorded")
    @ApiResponse(responseCode = "400", description = "Invalid answers or quiz has no questions",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Quiz or pupil not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Pupil is inactive",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "503", description = "school-class-service is unavailable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<QuizSubmitResponse> submit(
            @Parameter(description = "Quiz id", example = "1") @PathVariable Long id,
            @Valid @RequestBody QuizSubmitRequest request) {
        QuizSubmitResponse response = quizAttemptService.submit(id, request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/attempts/{attemptId}")
                .buildAndExpand(response.attemptId())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a quiz", description = "Also deletes all associated questions.")
    @ApiResponse(responseCode = "204", description = "Quiz deleted")
    @ApiResponse(responseCode = "404", description = "Quiz not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<Void> delete(@Parameter(description = "Quiz id", example = "1") @PathVariable Long id) {
        quizService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
