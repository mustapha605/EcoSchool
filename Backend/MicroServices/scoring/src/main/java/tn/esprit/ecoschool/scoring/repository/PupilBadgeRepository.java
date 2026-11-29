package tn.esprit.ecoschool.scoring.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.ecoschool.scoring.entity.PupilBadge;

public interface PupilBadgeRepository extends JpaRepository<PupilBadge, Long> {

    List<PupilBadge> findByPupilIdOrderByAwardedAtDescIdDesc(String pupilId);

    Optional<PupilBadge> findByPupilIdAndBadgeId(String pupilId, Long badgeId);

    boolean existsByPupilIdAndBadgeId(String pupilId, Long badgeId);

    /** Returns the number of deleted rows (0 or 1). */
    long deleteByPupilIdAndBadgeId(String pupilId, Long badgeId);

    /** Used to refuse deleting a badge that has been awarded. */
    long countByBadgeId(Long badgeId);
}
