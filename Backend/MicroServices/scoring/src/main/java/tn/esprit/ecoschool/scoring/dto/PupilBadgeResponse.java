package tn.esprit.ecoschool.scoring.dto;

import java.time.LocalDateTime;

public record PupilBadgeResponse(
        Long id,
        String pupilId,
        Long badgeId,
        LocalDateTime awardedAt,
        BadgeResponse badge) {
}
