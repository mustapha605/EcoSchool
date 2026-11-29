package com.awd.scoring.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Badge earned by a pupil")
public record PupilBadgeResponse(

        @Schema(example = "1")
        Long id,

        @Schema(description = "Pupil id (owned by MS1)", example = "1")
        String pupilId,

        @Schema(example = "2026-11-04T14:00:00")
        LocalDateTime awardedAt,

        BadgeResponse badge
) {
}
