package tn.esprit.ecoschool.scoring.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.ecoschool.scoring.common.config.ApiDocs;
import tn.esprit.ecoschool.scoring.dto.ClassLeaderboardEntryResponse;
import tn.esprit.ecoschool.scoring.dto.ClassScoreResponse;
import tn.esprit.ecoschool.scoring.dto.LeaderboardEntryResponse;
import tn.esprit.ecoschool.scoring.dto.PupilScoreResponse;
import tn.esprit.ecoschool.scoring.service.ScoreEntryService;

/** Computed resources: nothing is stored for them, they are calculated from the score entries. */
@RestController
@RequestMapping("/api")
@Tag(name = "Scores and leaderboards", description = "Computed resources (read only), calculated from the score entries. "
        + "pupilId and classId are not checked against MS1: an unknown pupil or class simply has 0 points.")
public class ScoringController {

    private final ScoreEntryService service;

    public ScoringController(ScoreEntryService service) {
        this.service = service;
    }

    @GetMapping("/hello")
    @Operation(summary = "Service status")
    public Map<String, String> hello() {
        return Map.of("service", "ms4-scoring", "status", "UP");
    }

    @GetMapping("/pupils/{pupilId}/score")
    @Operation(summary = "Total points of a pupil (use case \"Consulter son score\")",
            description = "An unknown pupil simply has 0 points.")
    public PupilScoreResponse getPupilScore(@PathVariable String pupilId) {
        return service.getPupilScore(pupilId);
    }

    @GetMapping("/classes/{classId}/score")
    @Operation(summary = "Total points of a class", description = "An unknown class simply has 0 points.")
    public ClassScoreResponse getClassScore(@PathVariable String classId) {
        return service.getClassScore(classId);
    }

    @GetMapping("/classes/leaderboard")
    @Operation(summary = "Classes ranked by points (use case \"Consulter le classement des classes\")",
            description = "limit: 1 to 100, default 10. Only classes that have at least one score entry appear.")
    @ApiResponse(responseCode = "200", description = "Ranked classes")
    @ApiResponse(responseCode = "400", description = "Invalid limit",
            content = @Content(mediaType = ApiDocs.PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(value = ApiDocs.EX_400_LIMIT)))
    public List<ClassLeaderboardEntryResponse> getClassesLeaderboard(@RequestParam(required = false) Integer limit) {
        return service.getClassLeaderboard(limit);
    }

    @GetMapping("/classes/{classId}/leaderboard")
    @Operation(summary = "Pupils of a class ranked by points", description = "limit: 1 to 100, default 10.")
    @ApiResponse(responseCode = "200", description = "Ranked pupils of the class")
    @ApiResponse(responseCode = "400", description = "Invalid limit",
            content = @Content(mediaType = ApiDocs.PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(value = ApiDocs.EX_400_LIMIT)))
    public List<LeaderboardEntryResponse> getClassLeaderboard(@PathVariable String classId,
                                                              @RequestParam(required = false) Integer limit) {
        return service.getLeaderboard(classId, limit);
    }

    @GetMapping("/leaderboard")
    @Operation(summary = "Global leaderboard of pupils", description = "Optional filter: classId. limit: 1 to 100, default 10.")
    @ApiResponse(responseCode = "200", description = "Ranked pupils")
    @ApiResponse(responseCode = "400", description = "Invalid limit",
            content = @Content(mediaType = ApiDocs.PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(value = ApiDocs.EX_400_LIMIT)))
    public List<LeaderboardEntryResponse> getLeaderboard(@RequestParam(required = false) String classId,
                                                         @RequestParam(required = false) Integer limit) {
        return service.getLeaderboard(classId, limit);
    }
}
