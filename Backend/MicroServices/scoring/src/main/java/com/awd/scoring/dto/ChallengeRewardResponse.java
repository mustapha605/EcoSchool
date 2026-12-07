package com.awd.scoring.dto;


/** Local data (score entry, total) + remote data (challenge read from MS2) in one response. */
public record ChallengeRewardResponse(

        ScoreEntryResponse scoreEntry,

        ChallengeDto challenge,

        long pupilTotalPoints
) {
}
