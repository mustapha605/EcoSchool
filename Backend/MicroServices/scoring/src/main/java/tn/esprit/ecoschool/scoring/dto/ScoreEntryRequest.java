package tn.esprit.ecoschool.scoring.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import tn.esprit.ecoschool.scoring.entity.SourceType;

/** Body of POST /api/score-entries. */
public record ScoreEntryRequest(
        @NotBlank @Size(max = 64) @Schema(example = "12") String pupilId,
        @NotBlank @Size(max = 64) @Schema(example = "3") String classId,
        @NotNull @Schema(example = "QUIZ") SourceType sourceType,
        @NotBlank @Size(max = 64) @Schema(example = "quiz-45") String sourceId,
        @NotNull @Positive @Schema(example = "20") Integer points,
        @PastOrPresent @Schema(description = "Optional, defaults to now, cannot be in the future",
                example = "2026-11-25T10:30:00") LocalDateTime createdAt) {
}
