package com.awd.scoring.mapper;

import com.awd.scoring.dto.BadgeRequest;
import com.awd.scoring.dto.BadgeResponse;
import com.awd.scoring.dto.PageResponse;
import com.awd.scoring.dto.PupilBadgeResponse;
import com.awd.scoring.dto.ScoreEntryRequest;
import com.awd.scoring.dto.ScoreEntryResponse;
import com.awd.scoring.entity.Badge;
import com.awd.scoring.entity.PupilBadge;
import com.awd.scoring.entity.ScoreEntry;
import org.springframework.data.domain.Page;

import java.time.LocalDateTime;

/** Converts between entities and DTOs. */
public final class ScoringMapper {

    private ScoringMapper() {
    }

    // ---------- Badge ----------

    public static Badge toEntity(BadgeRequest request) {
        Badge badge = new Badge();
        updateEntity(badge, request);
        return badge;
    }

    /** PUT: copies every field; a field that is not sent goes back to its default value. */
    public static void updateEntity(Badge badge, BadgeRequest request) {
        badge.setCode(request.code().trim());
        badge.setName(request.name().trim());
        badge.setDescription(request.description());
        badge.setRequiredPoints(request.requiredPoints() == null ? 0 : request.requiredPoints());
    }

    public static BadgeResponse toResponse(Badge badge) {
        return new BadgeResponse(badge.getId(), badge.getCode(), badge.getName(),
                badge.getDescription(), badge.getRequiredPoints());
    }

    // ---------- PupilBadge ----------

    public static PupilBadgeResponse toResponse(PupilBadge pupilBadge) {
        return new PupilBadgeResponse(pupilBadge.getId(), pupilBadge.getPupilId(),
                pupilBadge.getAwardedAt(), toResponse(pupilBadge.getBadge()));
    }

    // ---------- ScoreEntry ----------

    public static ScoreEntry toEntity(ScoreEntryRequest request) {
        LocalDateTime createdAt = request.createdAt() != null ? request.createdAt() : LocalDateTime.now();
        return new ScoreEntry(request.pupilId().trim(), request.classId().trim(), request.sourceType(),
                request.sourceId().trim(), request.points(), createdAt);
    }

    public static ScoreEntryResponse toResponse(ScoreEntry entry) {
        return new ScoreEntryResponse(entry.getId(), entry.getPupilId(), entry.getClassId(),
                entry.getSourceType(), entry.getSourceId(), entry.getPoints(), entry.getCreatedAt());
    }

    /** Spring's Page starts at 0, the API starts at 1. */
    public static PageResponse<ScoreEntryResponse> toPage(Page<ScoreEntry> page) {
        return new PageResponse<>(
                page.getContent().stream().map(ScoringMapper::toResponse).toList(),
                page.getNumber() + 1,
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }
}
