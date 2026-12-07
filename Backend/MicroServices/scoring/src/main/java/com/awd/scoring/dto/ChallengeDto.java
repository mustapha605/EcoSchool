package com.awd.scoring.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

/**
 * Copy of the Challenge JSON returned by MS2 (GET /api/challenges/{id}).
 * MS4 never stores it: only the challenge id is kept (inside the sourceId of the score entry).
 */
public record ChallengeDto(

        Long id,

        String title,

        String description,

        String category,

        Integer targetPoints,

        Integer durationDays,

        LocalDate startDate,

        LocalDate endDate,

        String status
) {
}
