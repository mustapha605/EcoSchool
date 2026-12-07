package com.awd.scoring.dto;

/**
 * Event published by MS2 on the exchange "eco.events" with the routing key "submission.approved".
 * Same fields as com.awd.challenge.dto.SubmissionReviewedEvent of MS2 (the class itself is not shared:
 * the JSON is converted into this record thanks to TypePrecedence.INFERRED, see RabbitConfig).
 */
public record SubmissionApprovedEvent(
        Long submissionId,
        Long challengeId,
        Long classId,
        Long pupilId,
        Long teacherId,
        Integer points,
        String status
) {
}
