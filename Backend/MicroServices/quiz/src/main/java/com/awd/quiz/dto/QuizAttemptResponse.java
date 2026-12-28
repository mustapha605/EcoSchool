package com.awd.quiz.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Stored quiz attempt returned by the API")
public record QuizAttemptResponse(

        @Schema(example = "1")
        Long attemptId,

        @Schema(example = "2")
        Long quizId,

        @Schema(example = "12")
        Long pupilId,

        @Schema(example = "3")
        Long classId,

        @Schema(example = "2")
        int score,

        @Schema(example = "2")
        int total,

        @Schema(example = "true")
        boolean passed,

        @Schema(example = "20")
        int pointsAwarded,

        @Schema(example = "2026-12-27T18:45:00Z")
        Instant submittedAt
) {
}
