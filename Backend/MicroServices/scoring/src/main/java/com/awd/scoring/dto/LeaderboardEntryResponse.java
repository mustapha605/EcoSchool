package com.awd.scoring.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "One line of the pupils leaderboard")
public record LeaderboardEntryResponse(

        @Schema(example = "1")
        int rank,

        @Schema(example = "4")
        String pupilId,

        @Schema(example = "2")
        String classId,

        @Schema(example = "320")
        long totalPoints
) {
}
