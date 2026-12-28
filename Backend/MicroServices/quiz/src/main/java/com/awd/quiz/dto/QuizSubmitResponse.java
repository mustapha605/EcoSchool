package com.awd.quiz.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Result returned after submitting a quiz")
public record QuizSubmitResponse(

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
        int pointsAwarded
) {
}
