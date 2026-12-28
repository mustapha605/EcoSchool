package com.awd.quiz.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Single answer submitted by a pupil")
public record AnswerSubmissionRequest(

        @Schema(description = "Question id", example = "1")
        @NotNull(message = "questionId is required")
        @Positive(message = "questionId must be positive")
        Long questionId,

        @Schema(description = "Selected option id", example = "3")
        @NotNull(message = "optionId is required")
        @Positive(message = "optionId must be positive")
        Long optionId
) {
}
