package tn.esprit.ecoschool.scoring.dto;

import java.time.LocalDateTime;
import tn.esprit.ecoschool.scoring.entity.SourceType;

public record ScoreEntryResponse(
        Long id,
        String pupilId,
        String classId,
        SourceType sourceType,
        String sourceId,
        int points,
        LocalDateTime createdAt) {
}
