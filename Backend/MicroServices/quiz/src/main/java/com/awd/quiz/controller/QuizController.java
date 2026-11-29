package com.awd.quiz.controller;

import com.awd.quiz.dto.QuizRequest;
import com.awd.quiz.dto.QuizResponse;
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

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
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
