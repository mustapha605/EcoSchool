package com.awd.quiz.controller;

import com.awd.quiz.dto.QuizAttemptResponse;
import com.awd.quiz.service.QuizAttemptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Quiz Attempts", description = "Endpoints to consult recorded quiz attempts")
public class QuizAttemptController {

    private final QuizAttemptService quizAttemptService;

    public QuizAttemptController(QuizAttemptService quizAttemptService) {
        this.quizAttemptService = quizAttemptService;
    }

    @GetMapping("/attempts/{id}")
    @Operation(summary = "Get a quiz attempt by id")
    @ApiResponse(responseCode = "200", description = "Attempt found")
    @ApiResponse(responseCode = "404", description = "Attempt not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public QuizAttemptResponse findById(@Parameter(description = "Attempt id", example = "1") @PathVariable Long id) {
        return quizAttemptService.findById(id);
    }

    @GetMapping("/pupils/{pupilId}/attempts")
    @Operation(summary = "List all quiz attempts for a pupil")
    @ApiResponse(responseCode = "200", description = "List of attempts")
    public List<QuizAttemptResponse> findByPupilId(
            @Parameter(description = "Pupil id", example = "12") @PathVariable Long pupilId) {
        return quizAttemptService.findByPupilId(pupilId);
    }
}
