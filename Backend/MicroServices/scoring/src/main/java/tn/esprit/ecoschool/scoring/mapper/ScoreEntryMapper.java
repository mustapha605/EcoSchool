package tn.esprit.ecoschool.scoring.mapper;

import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import tn.esprit.ecoschool.scoring.dto.PageResponse;
import tn.esprit.ecoschool.scoring.dto.ScoreEntryRequest;
import tn.esprit.ecoschool.scoring.dto.ScoreEntryResponse;
import tn.esprit.ecoschool.scoring.entity.ScoreEntry;

/** Converts between ScoreEntry entities and their JSON representations. */
@Component
public class ScoreEntryMapper {

    public ScoreEntry toEntity(ScoreEntryRequest request) {
        LocalDateTime createdAt = request.createdAt() != null ? request.createdAt() : LocalDateTime.now();
        return new ScoreEntry(request.pupilId().trim(), request.classId().trim(), request.sourceType(),
                request.sourceId().trim(), request.points(), createdAt);
    }

    public ScoreEntryResponse toResponse(ScoreEntry entry) {
        return new ScoreEntryResponse(entry.getId(), entry.getPupilId(), entry.getClassId(),
                entry.getSourceType(), entry.getSourceId(), entry.getPoints(), entry.getCreatedAt());
    }

    /** Spring's Page is 0-based, the API is 1-based. */
    public PageResponse<ScoreEntryResponse> toPage(Page<ScoreEntry> page) {
        return new PageResponse<>(
                page.getContent().stream().map(this::toResponse).toList(),
                page.getNumber() + 1,
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }
}
