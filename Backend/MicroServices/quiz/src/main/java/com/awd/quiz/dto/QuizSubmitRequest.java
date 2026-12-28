package com.awd.quiz.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

@Schema(description = "Quiz submission payload")
public record QuizSubmitRequest(

        @Schema(description = "Pupil id", example = "12")
        @NotNull(message = "pupilId is required")
        @Positive(message = "pupilId must be positive")
        Long pupilId,

        @Schema(description = "Submitted answers")
        @NotEmpty(message = "answers cannot be empty")
        @Valid
        List<AnswerSubmissionRequest> answers
) {
}
