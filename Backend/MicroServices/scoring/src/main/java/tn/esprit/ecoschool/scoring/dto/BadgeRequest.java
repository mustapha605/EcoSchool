package tn.esprit.ecoschool.scoring.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** Body of POST /api/badges and PUT /api/badges/{id}: code and name are required. */
public record BadgeRequest(
        @NotBlank @Size(max = 50) @Schema(example = "ECO_STARTER") String code,
        @NotBlank @Size(max = 100) @Schema(example = "Eco Starter") String name,
        @Size(max = 255) @Schema(example = "First 100 points") String description,
        @PositiveOrZero @Schema(example = "100") Integer requiredPoints) {
}
