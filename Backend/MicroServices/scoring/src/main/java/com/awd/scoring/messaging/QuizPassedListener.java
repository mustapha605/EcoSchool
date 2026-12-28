package com.awd.scoring.messaging;

import com.awd.scoring.config.RabbitConfig;
import com.awd.scoring.dto.ScoreEntryResponse;
import com.awd.scoring.exception.ConflictException;
import com.awd.scoring.mapper.ScoringMapper;
import com.awd.scoring.service.ScoreEntryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Consumer of the "quiz.passed" events of MS3 (quiz): the points of a passed quiz are recorded
 * with sourceType QUIZ, then the badges reached by the new total are awarded automatically.
 *
 * Same acknowledgement rules as SubmissionApprovedListener:
 * - processed, nothing to pay, or already counted (409) -> ack
 * - invalid event, unreadable JSON, database down        -> reject without requeue -> DLQ
 */
@Component
public class QuizPassedListener {

    private static final Logger log = LoggerFactory.getLogger(QuizPassedListener.class);

    private final ScoreEntryService scoreEntryService;

    public QuizPassedListener(ScoreEntryService scoreEntryService) {
        this.scoreEntryService = scoreEntryService;
    }

    @RabbitListener(queues = RabbitConfig.QUEUE_QUIZ_PASSED)
    public void onQuizPassed(QuizPassedEvent event) {
        log.info("Event quiz.passed received: {}", event);

        if (isBlank(event.pupilId()) || isBlank(event.classId()) || event.attemptId() == null) {
            // Invalid message: it can never be processed -> DLQ (kept there to be analysed)
            throw new AmqpRejectAndDontRequeueException(
                    "Invalid event, pupilId, classId and attemptId are required: " + event);
        }
        if (event.points() == null || event.points() <= 0) {
            // Valid fact, but the quiz gives no points: ack and stop
            log.warn("Event ignored: quiz attempt {} gives no points ({})", event.attemptId(), event.points());
            return;
        }

        try {
            ScoreEntryResponse created = scoreEntryService.create(ScoringMapper.toQuizScoreEntry(
                    event.pupilId(), event.classId(), event.attemptId(), event.points()));
            log.info("Event processed: {} points recorded for pupil {} (quiz {}, attempt {}, score entry {})",
                    created.points(), created.pupilId(), event.quizId(), event.attemptId(), created.id());
        } catch (ConflictException ex) {
            // Idempotence: the same attempt delivered twice. Not an error -> ack, nothing to do.
            log.info("Event already processed, nothing to do: {}", ex.getMessage());
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank() || "null".equals(value);
    }
}
