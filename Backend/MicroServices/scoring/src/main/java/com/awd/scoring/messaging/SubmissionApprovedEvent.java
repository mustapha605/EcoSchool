package com.awd.scoring.messaging;

/**
 * Event "a submission has been approved", published by MS2 on the exchange "eco.events"
 * with the routing key "submission.approved".
 *
 * - An event describes a FACT that already happened (past tense): it gives no order.
 * - It carries the data the consumer needs (pupil, class, points): MS4 does not call MS2 back
 *   ("event-carried state transfer").
 * - Same fields as com.awd.challenge.dto.SubmissionReviewedEvent of MS2; the class itself is not shared,
 *   the JSON is converted into this record (TypePrecedence.INFERRED, see RabbitConfig).
 * - submissionId identifies the fact: MS4 stores it as sourceId "submission-{id}", so a duplicate
 *   delivery is detected and ignored (idempotence).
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
