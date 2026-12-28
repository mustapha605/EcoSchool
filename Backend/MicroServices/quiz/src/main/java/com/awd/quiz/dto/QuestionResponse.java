package com.awd.quiz.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Question returned by the API")
public record QuestionResponse(

        @Schema(example = "1")
        Long id,

        @Schema(example = "What can be recycled?")
        String text,

        @Schema(example = "Glass, paper and plastic can all be recycled.")
        String explanation,

        @Schema(nullable = true)
        List<AnswerOptionResponse> options
) {
}
