package com.awd.scoring.controller;

import com.awd.scoring.dto.AwardBadgeRequest;
import com.awd.scoring.dto.PupilBadgeResponse;
import com.awd.scoring.service.PupilBadgeService;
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
import java.util.List;

@RestController
@RequestMapping("/api/scoring/pupils/{pupilId}/badges")
@Tag(name = "Pupil badges", description = "Badges earned by a pupil (most are given automatically by POST /api/scoring/score-entries)")
public class PupilBadgeController {

    private final PupilBadgeService pupilBadgeService;

    public PupilBadgeController(PupilBadgeService pupilBadgeService) {
        this.pupilBadgeService = pupilBadgeService;
    }

    @GetMapping
    @Operation(summary = "List the badges of a pupil", description = "Newest first; empty list for an unknown pupil.")
    @ApiResponse(responseCode = "200", description = "List of badges")
    public List<PupilBadgeResponse> findByPupil(@Parameter(description = "Pupil id", example = "4") @PathVariable String pupilId) {
        return pupilBadgeService.findByPupil(pupilId);
    }

    @GetMapping("/{badgeId}")
    @Operation(summary = "Get one badge of a pupil")
    @ApiResponse(responseCode = "200", description = "The pupil has this badge")
    @ApiResponse(responseCode = "404", description = "The pupil does not have this badge",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public PupilBadgeResponse findOne(@Parameter(description = "Pupil id", example = "4") @PathVariable String pupilId,
                                      @Parameter(description = "Badge id", example = "1") @PathVariable Long badgeId) {
        return pupilBadgeService.findOne(pupilId, badgeId);
    }

    @PostMapping
    @Operation(summary = "Give a badge to a pupil (manual award)")
    @ApiResponse(responseCode = "201", description = "Badge awarded")
    @ApiResponse(responseCode = "400", description = "Invalid input",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Badge not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "The pupil already has this badge",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<PupilBadgeResponse> award(@Parameter(description = "Pupil id", example = "3") @PathVariable String pupilId,
                                                    @Valid @RequestBody AwardBadgeRequest request) {
        PupilBadgeResponse created = pupilBadgeService.award(pupilId, request.badgeId());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{badgeId}").buildAndExpand(created.badge().id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @DeleteMapping("/{badgeId}")
    @Operation(summary = "Take a badge back from a pupil")
    @ApiResponse(responseCode = "204", description = "Badge removed")
    @ApiResponse(responseCode = "404", description = "The pupil does not have this badge",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<Void> revoke(@Parameter(description = "Pupil id", example = "3") @PathVariable String pupilId,
                                       @Parameter(description = "Badge id", example = "4") @PathVariable Long badgeId) {
        pupilBadgeService.revoke(pupilId, badgeId);
        return ResponseEntity.noContent().build();
    }
}
