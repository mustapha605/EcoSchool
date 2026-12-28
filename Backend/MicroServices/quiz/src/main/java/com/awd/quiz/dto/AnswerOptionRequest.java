package com.awd.quiz.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Answer option attached to a question")
public record AnswerOptionRequest(

        @Schema(description = "Option text", example = "Glass bottle")
        @NotBlank(message = "text is required")
        @Size(max = 500)
        String text,

        @Schema(description = "Whether this option is correct", example = "true")
        Boolean correct
) {
}
