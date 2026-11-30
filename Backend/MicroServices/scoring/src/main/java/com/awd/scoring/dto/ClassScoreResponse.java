package com.awd.scoring.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Total points of a class")
public record ClassScoreResponse(

        @Schema(example = "1")
        String classId,

        @Schema(example = "290")
        long totalPoints
) {
}
