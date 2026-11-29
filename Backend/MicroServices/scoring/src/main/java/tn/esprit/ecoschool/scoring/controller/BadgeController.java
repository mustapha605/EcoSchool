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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.ecoschool.scoring.common.config.ApiDocs;
import tn.esprit.ecoschool.scoring.dto.BadgePatchRequest;
import tn.esprit.ecoschool.scoring.dto.BadgeRequest;
import tn.esprit.ecoschool.scoring.dto.BadgeResponse;
import tn.esprit.ecoschool.scoring.entity.Badge;
import tn.esprit.ecoschool.scoring.mapper.BadgeMapper;
import tn.esprit.ecoschool.scoring.service.BadgeService;

@RestController
@RequestMapping("/api/badges")
@Tag(name = "Badges", description = "Badge catalogue. requiredPoints > 0: the badge is awarded automatically "
        + "when a pupil's total reaches it. requiredPoints = 0: special badge, awarded manually only. "
        + "Changing requiredPoints does not award badges retroactively: the rule is checked at the next score entry.")
public class BadgeController {

    private final BadgeService service;
    private final BadgeMapper mapper;

    public BadgeController(BadgeService service, BadgeMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    @Operation(summary = "List the badges", description = "Sorted by requiredPoints.")
    public List<BadgeResponse> list() {
        return service.findAll().stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Read one badge")
    @ApiResponse(responseCode = "200", description = "Badge found")
    @ApiResponse(responseCode = "404", description = "Badge not found",
            content = @Content(mediaType = ApiDocs.PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(value = ApiDocs.EX_404_BADGE)))
    public BadgeResponse getById(@PathVariable Long id) {
        return mapper.toResponse(service.findById(id));
    }

    @PostMapping
    @Operation(summary = "Create a badge", description = "code and name are required and must be unique.")
    @ApiResponse(responseCode = "201", description = "Badge created (Location header = URI of the new badge)",
            content = @Content(schema = @Schema(implementation = BadgeResponse.class)))
    @ApiResponse(responseCode = "400", description = "Missing or invalid field",
            content = @Content(mediaType = ApiDocs.PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(value = ApiDocs.EX_400_BADGE)))
    @ApiResponse(responseCode = "409", description = "Badge code or name already used",
            content = @Content(mediaType = ApiDocs.PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(value = ApiDocs.EX_409_BADGE_UNIQUE)))
    public ResponseEntity<BadgeResponse> create(@Valid @RequestBody BadgeRequest request) {
        Badge created = service.create(request);
        return ResponseEntity.created(URI.create("/api/badges/" + created.getId()))
                .body(mapper.toResponse(created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace a badge", description = "Fields that are not sent go back to their default value.")
    @ApiResponse(responseCode = "200", description = "Badge replaced")
    @ApiResponse(responseCode = "400", description = "Missing or invalid field",
            content = @Content(mediaType = ApiDocs.PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(value = ApiDocs.EX_400_BADGE)))
    @ApiResponse(responseCode = "404", description = "Badge not found",
            content = @Content(mediaType = ApiDocs.PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(value = ApiDocs.EX_404_BADGE)))
    @ApiResponse(responseCode = "409", description = "Badge code or name already used",
            content = @Content(mediaType = ApiDocs.PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(value = ApiDocs.EX_409_BADGE_UNIQUE)))
    public BadgeResponse replace(@PathVariable Long id, @Valid @RequestBody BadgeRequest request) {
        return mapper.toResponse(service.replace(id, request));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Partially update a badge",
            description = "Only the fields that are sent are changed; at least one is required.")
    @ApiResponse(responseCode = "200", description = "Badge updated")
    @ApiResponse(responseCode = "400", description = "Invalid field, or empty body",
            content = @Content(mediaType = ApiDocs.PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(value = ApiDocs.EX_400_EMPTY_PATCH)))
    @ApiResponse(responseCode = "404", description = "Badge not found",
            content = @Content(mediaType = ApiDocs.PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(value = ApiDocs.EX_404_BADGE)))
    @ApiResponse(responseCode = "409", description = "Badge code or name already used",
            content = @Content(mediaType = ApiDocs.PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(value = ApiDocs.EX_409_BADGE_UNIQUE)))
    public BadgeResponse patch(@PathVariable Long id, @Valid @RequestBody BadgePatchRequest request) {
        return mapper.toResponse(service.patch(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a badge", description = "Only a badge that has never been awarded can be deleted.")
    @ApiResponse(responseCode = "204", description = "Deleted")
    @ApiResponse(responseCode = "404", description = "Badge not found",
            content = @Content(mediaType = ApiDocs.PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(value = ApiDocs.EX_404_BADGE)))
    @ApiResponse(responseCode = "409", description = "The badge has been awarded and cannot be deleted",
            content = @Content(mediaType = ApiDocs.PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(value = ApiDocs.EX_409_BADGE_AWARDED)))
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
