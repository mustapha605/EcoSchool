package com.awd.scoring.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "One line of the classes leaderboard")
public record ClassLeaderboardEntryResponse(

        @Schema(example = "1")
        int rank,

        @Schema(example = "2")
        String classId,

        @Schema(example = "380")
        long totalPoints
) {
}
