package tn.esprit.ecoschool.scoring.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.ecoschool.scoring.common.config.ApiDocs;
import tn.esprit.ecoschool.scoring.dto.AwardBadgeRequest;
import tn.esprit.ecoschool.scoring.dto.PupilBadgeResponse;
import tn.esprit.ecoschool.scoring.entity.PupilBadge;
import tn.esprit.ecoschool.scoring.mapper.PupilBadgeMapper;
import tn.esprit.ecoschool.scoring.service.PupilBadgeService;

@RestController
@RequestMapping("/api/pupils/{pupilId}/badges")
@Tag(name = "Pupil badges", description = "Badges earned by a pupil (pupilId is owned by MS1). "
        + "Most badges are awarded automatically by POST /api/score-entries; POST here is the manual award "
        + "(for example the special badges with requiredPoints = 0). "
        + "Deleting a score entry does not take back the badges already earned.")
public class PupilBadgeController {

    private final PupilBadgeService service;
    private final PupilBadgeMapper mapper;

    public PupilBadgeController(PupilBadgeService service, PupilBadgeMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    @Operation(summary = "Badges earned by a pupil", description = "Newest first. Empty list for an unknown pupil.")
    public List<PupilBadgeResponse> list(@PathVariable String pupilId) {
        return service.findByPupil(pupilId).stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{badgeId}")
    @Operation(summary = "Read one badge earned by a pupil")
    @ApiResponse(responseCode = "200", description = "The pupil has this badge")
    @ApiResponse(responseCode = "404", description = "The pupil does not have this badge",
            content = @Content(mediaType = ApiDocs.PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(value = ApiDocs.EX_404_PUPIL_BADGE)))
    public PupilBadgeResponse getOne(@PathVariable String pupilId, @PathVariable Long badgeId) {
        return mapper.toResponse(service.findOne(pupilId, badgeId));
    }

    @PostMapping
    @Operation(summary = "Award a badge to a pupil (manual award)")
    @ApiResponse(responseCode = "201",
            description = "Badge awarded (Location header = /api/pupils/{pupilId}/badges/{badgeId})",
            content = @Content(schema = @Schema(implementation = PupilBadgeResponse.class)))
    @ApiResponse(responseCode = "400", description = "Missing or invalid badgeId",
            content = @Content(mediaType = ApiDocs.PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(value = ApiDocs.EX_400_AWARD)))
    @ApiResponse(responseCode = "404", description = "Badge not found",
            content = @Content(mediaType = ApiDocs.PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(value = ApiDocs.EX_404_BADGE)))
    @ApiResponse(responseCode = "409", description = "The pupil already has this badge",
            content = @Content(mediaType = ApiDocs.PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(value = ApiDocs.EX_409_ALREADY_AWARDED)))
    public ResponseEntity<PupilBadgeResponse> award(@PathVariable String pupilId,
                                                    @Valid @RequestBody AwardBadgeRequest request) {
        PupilBadge awarded = service.award(pupilId, request.badgeId());
        URI location = URI.create("/api/pupils/" + pupilId + "/badges/" + awarded.getBadge().getId());
        return ResponseEntity.created(location).body(mapper.toResponse(awarded));
    }

    @DeleteMapping("/{badgeId}")
    @Operation(summary = "Take a badge back from a pupil")
    @ApiResponse(responseCode = "204", description = "Badge removed from the pupil")
    @ApiResponse(responseCode = "404", description = "The pupil does not have this badge",
            content = @Content(mediaType = ApiDocs.PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(value = ApiDocs.EX_404_PUPIL_BADGE)))
    public ResponseEntity<Void> revoke(@PathVariable String pupilId, @PathVariable Long badgeId) {
        service.revoke(pupilId, badgeId);
        return ResponseEntity.noContent().build();
    }
}
