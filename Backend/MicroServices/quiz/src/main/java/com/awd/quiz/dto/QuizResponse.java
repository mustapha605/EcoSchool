package com.awd.quiz.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Quiz returned by the API")
public record QuizResponse(

        @Schema(example = "1")
        Long id,

        @Schema(example = "Eco-Awareness Quiz")
        String title,

        @Schema(example = "Recycling")
        String topic,

        @Schema(example = "EASY")
        String difficulty,

        @Schema(example = "20")
        Integer pointsAwarded,

        @Schema(example = "true")
        Boolean active,

        @Schema(nullable = true)
        List<QuestionResponse> questions
) {
}
