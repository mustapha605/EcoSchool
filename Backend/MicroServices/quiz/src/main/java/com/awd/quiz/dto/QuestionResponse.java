package com.awd.quiz.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Question returned by the API")
public record QuestionResponse(

        @Schema(example = "1")
        Long id,

        @Schema(example = "What can be recycled?")
        String text,

        @Schema(example = "Glass, paper and plastic can all be recycled.")
        String explanation
) {
}
