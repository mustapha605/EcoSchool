package tn.esprit.ecoschool.scoring.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.ecoschool.scoring.dto.BadgeResponse;
import tn.esprit.ecoschool.scoring.entity.Badge;

@Component
public class BadgeMapper {

    public BadgeResponse toResponse(Badge badge) {
        return new BadgeResponse(badge.getId(), badge.getCode(), badge.getName(),
                badge.getDescription(), badge.getRequiredPoints());
    }
}
