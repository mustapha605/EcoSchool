package com.awd.scoring.repository;

import com.awd.scoring.entity.PupilBadge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PupilBadgeRepository extends JpaRepository<PupilBadge, Long> {

    List<PupilBadge> findByPupilIdOrderByAwardedAtDescIdDesc(String pupilId);

    Optional<PupilBadge> findByPupilIdAndBadgeId(String pupilId, Long badgeId);

    boolean existsByPupilIdAndBadgeId(String pupilId, Long badgeId);

    /** Used to refuse deleting a badge that has been awarded. */
    long countByBadgeId(Long badgeId);
}
