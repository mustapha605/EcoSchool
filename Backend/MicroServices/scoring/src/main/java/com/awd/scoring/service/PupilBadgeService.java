package com.awd.scoring.service;

import com.awd.scoring.dto.PupilBadgeResponse;
import com.awd.scoring.entity.Badge;
import com.awd.scoring.entity.PupilBadge;
import com.awd.scoring.exception.ConflictException;
import com.awd.scoring.exception.ResourceNotFoundException;
import com.awd.scoring.mapper.ScoringMapper;
import com.awd.scoring.repository.BadgeRepository;
import com.awd.scoring.repository.PupilBadgeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class PupilBadgeService {

    private final PupilBadgeRepository pupilBadgeRepository;
    private final BadgeRepository badgeRepository;
    private final BadgeService badgeService;

    public PupilBadgeService(PupilBadgeRepository pupilBadgeRepository, BadgeRepository badgeRepository,
                             BadgeService badgeService) {
        this.pupilBadgeRepository = pupilBadgeRepository;
        this.badgeRepository = badgeRepository;
        this.badgeService = badgeService;
    }

    @Transactional(readOnly = true)
    public List<PupilBadgeResponse> findByPupil(String pupilId) {
        return pupilBadgeRepository.findByPupilIdOrderByAwardedAtDescIdDesc(pupilId).stream()
                .map(ScoringMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PupilBadgeResponse findOne(String pupilId, Long badgeId) {
        return ScoringMapper.toResponse(getPupilBadge(pupilId, badgeId));
    }

    /** Manual award: the badge must exist (404) and a pupil gets a badge only once (409). */
    public PupilBadgeResponse award(String pupilId, Long badgeId) {
        Badge badge = badgeService.getBadge(badgeId);
        if (pupilBadgeRepository.existsByPupilIdAndBadgeId(pupilId, badgeId)) {
            throw new ConflictException("Pupil " + pupilId + " already has badge " + badgeId);
        }
        PupilBadge saved = pupilBadgeRepository.save(new PupilBadge(pupilId, badge, LocalDateTime.now()));
        return ScoringMapper.toResponse(saved);
    }

    /** Automatic award, called after each new score entry: badges with 0 < requiredPoints <= total. */
    public void awardReachedBadges(String pupilId, long totalPoints) {
        int points = (int) Math.min(totalPoints, Integer.MAX_VALUE);
        for (Badge badge : badgeRepository
                .findByRequiredPointsGreaterThanAndRequiredPointsLessThanEqualOrderByRequiredPointsAsc(0, points)) {
            if (!pupilBadgeRepository.existsByPupilIdAndBadgeId(pupilId, badge.getId())) {
                pupilBadgeRepository.save(new PupilBadge(pupilId, badge, LocalDateTime.now()));
            }
        }
    }

    public void revoke(String pupilId, Long badgeId) {
        pupilBadgeRepository.delete(getPupilBadge(pupilId, badgeId));
    }

    private PupilBadge getPupilBadge(String pupilId, Long badgeId) {
        return pupilBadgeRepository.findByPupilIdAndBadgeId(pupilId, badgeId)
                .orElseThrow(() -> new ResourceNotFoundException("Pupil " + pupilId + " does not have badge " + badgeId));
    }
}
