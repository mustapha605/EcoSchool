package tn.esprit.ecoschool.scoring.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.ecoschool.scoring.common.exception.ConflictException;
import tn.esprit.ecoschool.scoring.common.exception.ResourceNotFoundException;
import tn.esprit.ecoschool.scoring.entity.Badge;
import tn.esprit.ecoschool.scoring.entity.PupilBadge;
import tn.esprit.ecoschool.scoring.repository.BadgeRepository;
import tn.esprit.ecoschool.scoring.repository.PupilBadgeRepository;

/** Business logic for the badges earned by pupils. */
@Service
@Transactional
public class PupilBadgeService {

    private final PupilBadgeRepository repository;
    private final BadgeRepository badgeRepository;

    public PupilBadgeService(PupilBadgeRepository repository, BadgeRepository badgeRepository) {
        this.repository = repository;
        this.badgeRepository = badgeRepository;
    }

    @Transactional(readOnly = true)
    public List<PupilBadge> findByPupil(String pupilId) {
        return repository.findByPupilIdOrderByAwardedAtDescIdDesc(pupilId);
    }

    @Transactional(readOnly = true)
    public PupilBadge findOne(String pupilId, Long badgeId) {
        return repository.findByPupilIdAndBadgeId(pupilId, badgeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Pupil " + pupilId + " does not have badge " + badgeId));
    }

    /** Manual award. Rules: the badge must exist (404); a pupil gets a given badge only once (409). */
    public PupilBadge award(String pupilId, Long badgeId) {
        Badge badge = badgeRepository.findById(badgeId)
                .orElseThrow(() -> new ResourceNotFoundException("Badge " + badgeId + " not found"));
        if (repository.existsByPupilIdAndBadgeId(pupilId, badgeId)) {
            throw new ConflictException("Pupil " + pupilId + " already has badge " + badgeId);
        }
        return repository.save(new PupilBadge(pupilId, badge, LocalDateTime.now()));
    }

    /**
     * Automatic award (use case "Attribuer un badge", extends "Calculer points et classement"):
     * gives the pupil every badge with requiredPoints > 0 reached by the total and not owned yet.
     * Badges with requiredPoints = 0 are never awarded automatically.
     *
     * @return the badges awarded by this call (empty if none)
     */
    public List<PupilBadge> awardReachedBadges(String pupilId, long totalPoints) {
        int points = (int) Math.min(totalPoints, Integer.MAX_VALUE);
        List<PupilBadge> awarded = new ArrayList<>();
        for (Badge badge : badgeRepository
                .findByRequiredPointsGreaterThanAndRequiredPointsLessThanEqualOrderByRequiredPointsAsc(0, points)) {
            if (!repository.existsByPupilIdAndBadgeId(pupilId, badge.getId())) {
                awarded.add(repository.save(new PupilBadge(pupilId, badge, LocalDateTime.now())));
            }
        }
        return awarded;
    }

    public void revoke(String pupilId, Long badgeId) {
        long deleted = repository.deleteByPupilIdAndBadgeId(pupilId, badgeId);
        if (deleted == 0) {
            throw new ResourceNotFoundException("Pupil " + pupilId + " does not have badge " + badgeId);
        }
    }
}
