package com.awd.scoring.dto;

import com.awd.scoring.entity.SourceType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Score entry returned by the API")
public record ScoreEntryResponse(

        @Schema(example = "1")
        Long id,

        @Schema(example = "1")
        String pupilId,

        @Schema(example = "1")
        String classId,

        @Schema(example = "QUIZ")
        SourceType sourceType,

        @Schema(example = "quiz-result-10")
        String sourceId,

        @Schema(example = "20")
        int points,

        @Schema(example = "2026-11-25T10:30:00")
        LocalDateTime createdAt
) {
}
