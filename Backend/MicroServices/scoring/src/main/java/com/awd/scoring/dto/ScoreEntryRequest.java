package com.awd.scoring.dto;

import com.awd.scoring.entity.SourceType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Schema(description = "Points gained by a pupil (sent by MS2 or MS3)")
public record ScoreEntryRequest(

        @Schema(description = "Pupil id (owned by MS1)", example = "1")
        @NotBlank(message = "pupilId is required")
        @Size(max = 64, message = "pupilId must be at most 64 characters")
        String pupilId,

        @Schema(description = "Class id (owned by MS1)", example = "1")
        @NotBlank(message = "classId is required")
        @Size(max = 64, message = "classId must be at most 64 characters")
        String classId,

        @Schema(description = "Where the points come from", example = "QUIZ")
        @NotNull(message = "sourceType is required")
        SourceType sourceType,

        @Schema(description = "Id of the event in the source service (unique per sourceType)", example = "quiz-result-10")
        @NotBlank(message = "sourceId is required")
        @Size(max = 64, message = "sourceId must be at most 64 characters")
        String sourceId,

        @Schema(example = "20")
        @NotNull(message = "points is required")
        @Positive(message = "points must be greater than 0")
        Integer points,

        @Schema(description = "Optional, defaults to now", example = "2026-11-25T10:30:00")
        @PastOrPresent(message = "createdAt cannot be in the future")
        LocalDateTime createdAt
) {
}
