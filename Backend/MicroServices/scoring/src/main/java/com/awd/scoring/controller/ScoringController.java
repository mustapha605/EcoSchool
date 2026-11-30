package com.awd.scoring.controller;

import com.awd.scoring.dto.ClassLeaderboardEntryResponse;
import com.awd.scoring.dto.ClassScoreResponse;
import com.awd.scoring.dto.LeaderboardEntryResponse;
import com.awd.scoring.dto.PupilScoreResponse;
import com.awd.scoring.service.ScoreEntryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/scoring")
@Tag(name = "Scores and leaderboards", description = "Read only, computed from the score entries")
public class ScoringController {

    private static final Logger log = LoggerFactory.getLogger(ScoringController.class);

    private final ScoreEntryService scoreEntryService;
    private final String instanceId;

    public ScoringController(ScoreEntryService scoreEntryService,
                             @Value("${eureka.instance.instance-id:scoring-service}") String instanceId) {
        this.scoreEntryService = scoreEntryService;
        this.instanceId = instanceId;
    }

    @GetMapping("/hello")
    @Operation(summary = "Service status", description = "instance shows which instance answered: "
            + "call it several times through the gateway to see the load balancing.")
    public Map<String, String> hello() {
        log.info("GET /api/scoring/hello served by instance {}", instanceId);
        return Map.of("service", "scoring-service", "status", "UP", "instance", instanceId);
    }

    @GetMapping("/pupils/{pupilId}/score")
    @Operation(summary = "Total points of a pupil", description = "An unknown pupil has 0 points.")
    public PupilScoreResponse getPupilScore(@Parameter(description = "Pupil id", example = "1") @PathVariable String pupilId) {
        return scoreEntryService.getPupilScore(pupilId);
    }

    @GetMapping("/classes/{classId}/score")
    @Operation(summary = "Total points of a class", description = "An unknown class has 0 points.")
    public ClassScoreResponse getClassScore(@Parameter(description = "Class id", example = "1") @PathVariable String classId) {
        return scoreEntryService.getClassScore(classId);
    }

    @GetMapping("/leaderboard")
    @Operation(summary = "Pupils leaderboard", description = "classId is optional; limit 1 to 100 (default 10).")
    @ApiResponse(responseCode = "200", description = "Ranked pupils")
    @ApiResponse(responseCode = "400", description = "Invalid limit",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public List<LeaderboardEntryResponse> getLeaderboard(
            @Parameter(description = "Only this class") @RequestParam(required = false) String classId,
            @Parameter(description = "Number of pupils") @RequestParam(required = false) Integer limit) {
        return scoreEntryService.getLeaderboard(classId, limit);
    }

    @GetMapping("/classes/{classId}/leaderboard")
    @Operation(summary = "Pupils leaderboard of one class", description = "limit 1 to 100 (default 10).")
    @ApiResponse(responseCode = "200", description = "Ranked pupils of the class")
    @ApiResponse(responseCode = "400", description = "Invalid limit",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public List<LeaderboardEntryResponse> getClassLeaderboard(
            @Parameter(description = "Class id", example = "1") @PathVariable String classId,
            @Parameter(description = "Number of pupils") @RequestParam(required = false) Integer limit) {
        return scoreEntryService.getLeaderboard(classId, limit);
    }

    @GetMapping("/classes/leaderboard")
    @Operation(summary = "Classes leaderboard", description = "limit 1 to 100 (default 10).")
    @ApiResponse(responseCode = "200", description = "Ranked classes")
    @ApiResponse(responseCode = "400", description = "Invalid limit",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public List<ClassLeaderboardEntryResponse> getClassesLeaderboard(
            @Parameter(description = "Number of classes") @RequestParam(required = false) Integer limit) {
        return scoreEntryService.getClassLeaderboard(limit);
    }
}
