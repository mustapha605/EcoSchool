package com.awd.scoring.service;

import com.awd.scoring.dto.ChallengeDto;
import com.awd.scoring.dto.ChallengeRewardRequest;
import com.awd.scoring.dto.ChallengeRewardResponse;
import com.awd.scoring.dto.ScoreEntryResponse;
import com.awd.scoring.exception.ConflictException;
import com.awd.scoring.feignClient.ChallengeClient;
import com.awd.scoring.mapper.ScoringMapper;
import org.springframework.stereotype.Service;

/**
 * Synchronous scenario: MS4 (consumer) calls MS2 (provider) with OpenFeign before recording points.
 * No @Transactional here: a database transaction must never stay open during a network call.
 * The only transaction is the one of ScoreEntryService.create, after MS2 has answered.
 */
@Service
public class ChallengeRewardService {

    private static final String ACTIVE = "ACTIVE";

    private final ChallengeClient challengeClient;
    private final ScoreEntryService scoreEntryService;

    public ChallengeRewardService(ChallengeClient challengeClient, ScoreEntryService scoreEntryService) {
        this.challengeClient = challengeClient;
        this.scoreEntryService = scoreEntryService;
    }

    /**
     * 1. read the challenge in MS2 (unknown challenge -> FeignException.NotFound -> 404)
     * 2. the challenge must be ACTIVE and give points -> otherwise 409
     * 3. record the points (same submission twice -> 409, badges awarded automatically)
     * 4. return the score entry + the challenge + the new total of the pupil
     */
    public ChallengeRewardResponse reward(ChallengeRewardRequest request) {
        ChallengeDto challenge = challengeClient.findById(request.challengeId());

        if (!ACTIVE.equalsIgnoreCase(challenge.status())) {
            throw new ConflictException("Challenge " + request.challengeId() + " is not active");
        }
        if (challenge.targetPoints() == null || challenge.targetPoints() <= 0) {
            throw new ConflictException("Challenge " + request.challengeId() + " gives no points");
        }

        ScoreEntryResponse scoreEntry = scoreEntryService.create(ScoringMapper.toSubmissionScoreEntry(
                request.pupilId(), request.classId(), request.submissionId(), challenge.targetPoints()));

        long pupilTotalPoints = scoreEntryService.getPupilScore(scoreEntry.pupilId()).totalPoints();
        return new ChallengeRewardResponse(scoreEntry, challenge, pupilTotalPoints);
    }

    /** Simply returns the challenge read in MS2 with OpenFeign. */
    public ChallengeDto getChallenge(Long id) {
        return challengeClient.findById(id);
    }
}
