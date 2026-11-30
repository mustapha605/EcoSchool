package com.awd.scoring.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Badge given manually to a pupil")
public record AwardBadgeRequest(

        @Schema(description = "Id of the badge", example = "4")
        @NotNull(message = "badgeId is required")
        Long badgeId
) {
}
