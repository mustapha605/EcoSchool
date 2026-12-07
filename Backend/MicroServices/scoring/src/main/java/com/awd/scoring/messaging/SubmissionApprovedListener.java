package com.awd.scoring.messaging;

import com.awd.scoring.config.RabbitConfig;
import com.awd.scoring.dto.ScoreEntryResponse;
import com.awd.scoring.dto.SubmissionApprovedEvent;
import com.awd.scoring.exception.ConflictException;
import com.awd.scoring.mapper.ScoringMapper;
import com.awd.scoring.service.ScoreEntryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Asynchronous scenario: consumes the "submission.approved" events of MS2.
 * No Feign call here: the event already contains everything (pupil, class, submission, points).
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
            log.warn("Event ignored: pupilId, classId and submissionId are required ({})", event);
            return;
        }
        if (event.points() == null || event.points() <= 0) {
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
            // Message delivered twice, or submission already rewarded by POST /api/scoring/challenge-rewards:
            // not an error, and the message must not be thrown again (it would come back in a loop)
            log.info("Event already processed, nothing to do: {}", ex.getMessage());
        }
    }
}
