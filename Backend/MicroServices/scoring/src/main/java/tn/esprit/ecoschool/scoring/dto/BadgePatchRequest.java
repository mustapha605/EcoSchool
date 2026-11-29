package tn.esprit.ecoschool.scoring.dto;

import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** Body of PATCH /api/badges/{id}: every field is optional, but at least one must be sent. */
public record BadgePatchRequest(
        @Size(min = 1, max = 50) String code,
        @Size(min = 1, max = 100) String name,
        @Size(max = 255) String description,
        @PositiveOrZero Integer requiredPoints) {
}
