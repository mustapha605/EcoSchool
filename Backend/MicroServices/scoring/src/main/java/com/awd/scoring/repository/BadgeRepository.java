package com.awd.scoring.repository;

import com.awd.scoring.entity.Badge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BadgeRepository extends JpaRepository<Badge, Long> {

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByNameIgnoreCase(String name);

    /** Used on update: the badge itself is ignored. */
    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    List<Badge> findAllByOrderByRequiredPointsAscIdAsc();

    /** Badges given automatically for a total: 0 < requiredPoints <= points. */
    List<Badge> findByRequiredPointsGreaterThanAndRequiredPointsLessThanEqualOrderByRequiredPointsAsc(int min, int max);
}
