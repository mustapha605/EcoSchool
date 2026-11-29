package com.awd.scoring.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Badge returned by the API")
public record BadgeResponse(

        @Schema(example = "1")
        Long id,

        @Schema(example = "ECO_STARTER")
        String code,

        @Schema(example = "Eco Starter")
        String name,

        @Schema(example = "Reach 50 points")
        String description,

        @Schema(example = "50")
        int requiredPoints
) {
}
