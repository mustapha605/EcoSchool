package com.awd.quiz.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Answer option returned by the API")
public record AnswerOptionResponse(

        @Schema(example = "1")
        Long id,

        @Schema(example = "Glass bottle")
        String text,

        @Schema(example = "true")
        boolean correct
) {
}
