package com.awd.scoring.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

@Schema(description = "Data used to create or replace a badge")
public record BadgeRequest(

        @Schema(description = "Unique badge code", example = "ECO_STARTER")
        @NotBlank(message = "code is required")
        @Size(max = 50, message = "code must be at most 50 characters")
        String code,

        @Schema(description = "Unique badge name", example = "Eco Starter")
        @NotBlank(message = "name is required")
        @Size(max = 100, message = "name must be at most 100 characters")
        String name,

        @Schema(description = "Badge description", example = "Reach 50 points")
        @Size(max = 255, message = "description must be at most 255 characters")
        String description,

        @Schema(description = "Points needed to get the badge automatically (0 = manual badge only)", example = "50")
        @PositiveOrZero(message = "requiredPoints must be 0 or more")
        Integer requiredPoints
) {
}
