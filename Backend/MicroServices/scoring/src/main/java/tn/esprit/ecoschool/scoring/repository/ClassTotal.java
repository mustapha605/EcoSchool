package tn.esprit.ecoschool.scoring.repository;

/** Projection of the class leaderboard query: total points of one class. */
public interface ClassTotal {

    String getClassId();

    Long getTotalPoints();
}
