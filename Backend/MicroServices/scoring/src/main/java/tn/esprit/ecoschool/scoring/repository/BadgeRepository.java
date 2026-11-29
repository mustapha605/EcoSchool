package tn.esprit.ecoschool.scoring.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.ecoschool.scoring.entity.Badge;

public interface BadgeRepository extends JpaRepository<Badge, Long> {

    boolean existsByCode(String code);

    boolean existsByName(String name);

    /** Used when updating a badge: the badge itself is ignored. */
    boolean existsByCodeAndIdNot(String code, Long id);

    boolean existsByNameAndIdNot(String name, Long id);

    /** Badges awarded automatically for a total: min < requiredPoints <= max (call with min = 0). */
    List<Badge> findByRequiredPointsGreaterThanAndRequiredPointsLessThanEqualOrderByRequiredPointsAsc(int min, int max);
}
