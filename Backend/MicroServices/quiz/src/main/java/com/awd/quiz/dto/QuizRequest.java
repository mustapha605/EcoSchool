package com.awd.quiz.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

@Schema(description = "Data used to create or update a quiz")
public record QuizRequest(

        @Schema(description = "Title of the quiz", example = "Eco-Awareness Quiz")
        @NotBlank(message = "title is required")
        @Size(max = 150)
        String title,

        @Schema(description = "Topic / theme of the quiz", example = "Recycling")
        String topic,

        @Schema(description = "Difficulty level", example = "EASY")
        String difficulty,

        @Schema(description = "Points awarded on completion", example = "20")
        Integer pointsAwarded,

        @Schema(description = "Whether the quiz is active", example = "true")
        Boolean active,

        @Schema(description = "Optional list of questions to create with the quiz")
        @Valid
        List<QuestionRequest> questions
) {
}
