package com.awd.scoring.controller;

import com.awd.scoring.dto.ChallengeDto;
import com.awd.scoring.dto.ChallengeRewardRequest;
import com.awd.scoring.dto.ChallengeRewardResponse;
import com.awd.scoring.service.ChallengeRewardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/scoring")
@Tag(name = "Challenge rewards", description = "Synchronous communication with MS2 (CHALLENGE-SERVICE) "
        + "through OpenFeign + Eureka: no URL written in the code")
public class ChallengeRewardController {

    private final ChallengeRewardService challengeRewardService;

    public ChallengeRewardController(ChallengeRewardService challengeRewardService) {
        this.challengeRewardService = challengeRewardService;
    }

    @PostMapping("/challenge-rewards")
    @Operation(summary = "Reward an approved challenge submission",
            description = "Reads the challenge in MS2 with OpenFeign, checks that it is ACTIVE and gives points, "
                    + "then records targetPoints for the pupil (sourceType SUBMISSION, sourceId submission-{id}). "
                    + "The badges reached by the new total are awarded automatically.")
    @ApiResponse(responseCode = "201", description = "Points recorded, response enriched with the challenge")
    @ApiResponse(responseCode = "400", description = "Invalid input",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Challenge not found in CHALLENGE-SERVICE",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Challenge not active, gives no points, "
            + "or submission already rewarded",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "502", description = "Unreadable response from CHALLENGE-SERVICE",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "503", description = "CHALLENGE-SERVICE unavailable (stopped, not in Eureka, "
            + "timeout or circuit breaker open)",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<ChallengeRewardResponse> reward(@Valid @RequestBody ChallengeRewardRequest request) {
        ChallengeRewardResponse created = challengeRewardService.reward(request);
        // The created resource is the score entry: /api/scoring/score-entries/{id}
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/scoring/score-entries/{id}").buildAndExpand(created.scoreEntry().id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/challenges/{challengeId}")
    @Operation(summary = "Read a challenge in MS2", description = "Simple OpenFeign call to "
            + "GET /api/challenges/{id} of CHALLENGE-SERVICE, found through Eureka.")
    @ApiResponse(responseCode = "200", description = "Challenge found in MS2")
    @ApiResponse(responseCode = "400", description = "Invalid parameter",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Challenge not found in CHALLENGE-SERVICE",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "502", description = "Unreadable response from CHALLENGE-SERVICE",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "503", description = "CHALLENGE-SERVICE unavailable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ChallengeDto getChallenge(@Parameter(description = "Challenge id (MS2)", example = "1")
                                     @PathVariable Long challengeId) {
        return challengeRewardService.getChallenge(challengeId);
    }
}
