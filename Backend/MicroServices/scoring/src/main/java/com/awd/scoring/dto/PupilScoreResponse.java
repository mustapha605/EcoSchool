package com.awd.scoring.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Total points of a pupil")
public record PupilScoreResponse(

        @Schema(example = "1")
        String pupilId,

        @Schema(example = "100")
        long totalPoints
) {
}
