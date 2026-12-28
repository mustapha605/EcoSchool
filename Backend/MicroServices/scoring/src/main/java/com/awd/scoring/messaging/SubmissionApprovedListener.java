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
 * Consumer of the "submission.approved" events of MS2 (asynchronous scenario).
 * No Feign call here: the event already contains everything (pupil, class, submission, points).
 *
 * Acknowledgement (spring.rabbitmq.listener.simple.default-requeue-rejected=false):
 * - the method returns normally        -> ack, the message is removed from the queue
 * - the method throws an exception     -> reject without requeue -> the message goes to the DLQ
 *   (unreadable JSON, invalid event, database down...). It is never sent back in a loop.
 */
@Component
public class SubmissionApprovedListener {

    private static final Logger log = LoggerFactory.getLogger(SubmissionApprovedListener.class);

    private final ScoreEntryService scoreEntryService;

    public SubmissionApprovedListener(ScoreEntryService scoreEntryService) {
        this.scoreEntryService = scoreEntryService;
    }

    @RabbitListener(queues = RabbitConfig.QUEUE_SUBMISSION_APPROVED)
    public void onSubmissionApproved(SubmissionApprovedEvent event) {
        log.info("Event submission.approved received: {}", event);

        if (event.pupilId() == null || event.classId() == null || event.submissionId() == null) {
            // Invalid message: it can never be processed -> DLQ (kept there to be analysed)
            throw new AmqpRejectAndDontRequeueException(
                    "Invalid event, pupilId, classId and submissionId are required: " + event);
        }
        if (event.points() == null || event.points() <= 0) {
            // Valid fact, but nothing to pay: ack and stop
            log.warn("Event ignored: submission {} gives no points ({})", event.submissionId(), event.points());
            return;
        }

        try {
            // Same sourceId "submission-{id}" as the synchronous scenario (ChallengeRewardService)
            ScoreEntryResponse created = scoreEntryService.create(ScoringMapper.toSubmissionScoreEntry(
                    String.valueOf(event.pupilId()), String.valueOf(event.classId()),
                    event.submissionId(), event.points()));
            log.info("Event processed: {} points recorded for pupil {} (submission {}, score entry {})",
                    created.points(), created.pupilId(), event.submissionId(), created.id());
        } catch (ConflictException ex) {
            // Idempotence: message delivered twice, or submission already rewarded by
            // POST /api/scoring/challenge-rewards. Not an error -> ack, nothing to do.
            log.info("Event already processed, nothing to do: {}", ex.getMessage());
        }
    }
}
