package tn.esprit.ecoschool.scoring.dto;

public record LeaderboardEntryResponse(int rank, String pupilId, String classId, long totalPoints) {
}
