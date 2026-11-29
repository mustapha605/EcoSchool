package com.awd.scoring.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

@Schema(description = "Partial update of a badge: only the fields that are sent are changed (at least one)")
public record BadgePatchRequest(

        @Schema(example = "ECO_STARTER")
        @Size(min = 1, max = 50, message = "code must be between 1 and 50 characters")
        String code,

        @Schema(example = "Eco Starter")
        @Size(min = 1, max = 100, message = "name must be between 1 and 100 characters")
        String name,

        @Schema(example = "Reach 50 points")
        @Size(max = 255, message = "description must be at most 255 characters")
        String description,

        @Schema(example = "80")
        @PositiveOrZero(message = "requiredPoints must be 0 or more")
        Integer requiredPoints
) {
}
