package tn.esprit.ecoschool.scoring.dto;

public record BadgeResponse(
        Long id,
        String code,
        String name,
        String description,
        int requiredPoints) {
}
