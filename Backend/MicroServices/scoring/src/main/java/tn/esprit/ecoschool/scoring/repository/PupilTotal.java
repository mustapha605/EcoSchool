package tn.esprit.ecoschool.scoring.repository;

/** Projection of the leaderboard query: total points of one pupil. */
public interface PupilTotal {

    String getPupilId();

    String getClassId();

    Long getTotalPoints();
}
