package com.awd.quiz.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Data used to create or update a question")
public record QuestionRequest(

        @Schema(description = "Question text", example = "What can be recycled?")
        @NotBlank(message = "text is required")
        @Size(max = 500)
        String text,

        @Schema(description = "Explanation shown after answering", example = "Glass, paper and plastic can all be recycled.")
        String explanation
) {
}
