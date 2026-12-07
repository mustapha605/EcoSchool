package com.awd.challenge.dto;

/**
 * Domain event published to RabbitMQ exchange "eco.events" when a submission is reviewed.
 */
public record SubmissionReviewedEvent(
        Long submissionId,
        Long challengeId,
        Long classId,
        Long pupilId,
        Long teacherId,
        Integer points,
        String status
) {
}
