package tn.esprit.ecoschool.scoring.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.ecoschool.scoring.dto.PupilBadgeResponse;
import tn.esprit.ecoschool.scoring.entity.PupilBadge;

@Component
public class PupilBadgeMapper {

    private final BadgeMapper badgeMapper;

    public PupilBadgeMapper(BadgeMapper badgeMapper) {
        this.badgeMapper = badgeMapper;
    }

    public PupilBadgeResponse toResponse(PupilBadge pupilBadge) {
        return new PupilBadgeResponse(pupilBadge.getId(), pupilBadge.getPupilId(),
                pupilBadge.getBadge().getId(), pupilBadge.getAwardedAt(),
                badgeMapper.toResponse(pupilBadge.getBadge()));
    }
}
