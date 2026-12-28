package com.awd.scoring.messaging;

/**
 * Event "a pupil has passed a quiz", published by MS3 (quiz) on the exchange "eco.events"
 * with the routing key "quiz.passed".
 *
 * - Same fields as the JSON sent by QuizAttemptService of MS3 (a Map on its side, a record here):
 *   pupilId and classId are sent as strings, points = pointsAwarded of the quiz.
 * - It carries everything MS4 needs: no call back to MS3 ("event-carried state transfer").
 * - attemptId identifies the fact: MS4 stores it as sourceId "quiz-attempt-{id}", so a duplicate
 *   delivery is detected and ignored (idempotence).
 */
public record QuizPassedEvent(
        Long attemptId,
        Long quizId,
        String pupilId,
        String classId,
        Integer points,
        String occurredAt
) {
}
