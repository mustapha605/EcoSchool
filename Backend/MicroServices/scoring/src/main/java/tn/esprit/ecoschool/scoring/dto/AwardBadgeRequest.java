package tn.esprit.ecoschool.scoring.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Body of POST /api/pupils/{pupilId}/badges. */
public record AwardBadgeRequest(
        @NotNull @Positive @Schema(example = "1") Long badgeId) {
}
