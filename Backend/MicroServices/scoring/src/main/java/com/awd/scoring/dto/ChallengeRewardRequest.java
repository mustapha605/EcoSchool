package com.awd.scoring.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChallengeRewardRequest(

        @NotBlank(message = "pupilId is required")
        @Size(max = 64, message = "pupilId must be at most 64 characters")
        String pupilId,

        @NotBlank(message = "classId is required")
        @Size(max = 64, message = "classId must be at most 64 characters")
        String classId,

        @NotNull(message = "challengeId is required")
        Long challengeId,

        @NotNull(message = "submissionId is required")
        Long submissionId
) {
}
