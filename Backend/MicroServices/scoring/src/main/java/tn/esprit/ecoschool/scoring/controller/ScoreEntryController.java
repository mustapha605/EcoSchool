package tn.esprit.ecoschool.scoring.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.ecoschool.scoring.common.config.ApiDocs;
import tn.esprit.ecoschool.scoring.dto.PageResponse;
import tn.esprit.ecoschool.scoring.dto.ScoreEntryRequest;
import tn.esprit.ecoschool.scoring.dto.ScoreEntryResponse;
import tn.esprit.ecoschool.scoring.entity.ScoreEntry;
import tn.esprit.ecoschool.scoring.entity.SourceType;
import tn.esprit.ecoschool.scoring.mapper.ScoreEntryMapper;
import tn.esprit.ecoschool.scoring.service.ScoreEntryService;

/** HTTP layer only: read the request, call the service, choose the status code. */
@RestController
@RequestMapping("/api/score-entries")
@Tag(name = "Score entries", description = "History of points gains (use case \"Calculer points et classement\"). "
        + "Recorded by MS2 when a submission is validated (sourceType SUBMISSION) and by MS3 when a quiz is passed "
        + "(sourceType QUIZ). There is no PUT or PATCH on purpose: the history must stay reliable, so an entry "
        + "is never modified. To correct a mistake, delete the entry and record a new one.")
public class ScoreEntryController {

    private final ScoreEntryService service;
    private final ScoreEntryMapper mapper;

    public ScoreEntryController(ScoreEntryService service, ScoreEntryMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    @Operation(summary = "List score entries",
            description = "Newest first. Optional filters: pupilId, classId, sourceType. Pagination: page (from 1), size (1 to 100).")
    @ApiResponse(responseCode = "200", description = "One page of score entries")
    @ApiResponse(responseCode = "400", description = "Invalid filter or pagination parameter",
            content = @Content(mediaType = ApiDocs.PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(value = ApiDocs.EX_400_PAGINATION)))
    public PageResponse<ScoreEntryResponse> list(
            @RequestParam(required = false) String pupilId,
            @RequestParam(required = false) String classId,
            @RequestParam(required = false) SourceType sourceType,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return mapper.toPage(service.findAll(pupilId, classId, sourceType, page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Read one score entry")
    @ApiResponse(responseCode = "200", description = "Score entry found")
    @ApiResponse(responseCode = "404", description = "Score entry not found",
            content = @Content(mediaType = ApiDocs.PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(value = ApiDocs.EX_404_SCORE_ENTRY)))
    public ScoreEntryResponse getById(@PathVariable Long id) {
        return mapper.toResponse(service.findById(id));
    }

    @PostMapping
    @Operation(summary = "Record points",
            description = "The same source event (sourceType + sourceId) can be recorded only once. "
                    + "createdAt is optional (defaults to now) and cannot be in the future. "
                    + "After saving, every badge with requiredPoints > 0 reached by the pupil's new total "
                    + "is awarded automatically (see GET /api/pupils/{pupilId}/badges).")
    @ApiResponse(responseCode = "201", description = "Points recorded (Location header = URI of the new entry)",
            content = @Content(schema = @Schema(implementation = ScoreEntryResponse.class)))
    @ApiResponse(responseCode = "400", description = "Missing or invalid field",
            content = @Content(mediaType = ApiDocs.PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(value = ApiDocs.EX_400_SCORE_ENTRY)))
    @ApiResponse(responseCode = "409", description = "This source event has already been recorded",
            content = @Content(mediaType = ApiDocs.PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(value = ApiDocs.EX_409_SOURCE)))
    public ResponseEntity<ScoreEntryResponse> create(@Valid @RequestBody ScoreEntryRequest request) {
        ScoreEntry created = service.create(request);
        return ResponseEntity.created(URI.create("/api/score-entries/" + created.getId()))
                .body(mapper.toResponse(created));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a score entry", description = "Badges already earned are kept.")
    @ApiResponse(responseCode = "204", description = "Deleted")
    @ApiResponse(responseCode = "404", description = "Score entry not found",
            content = @Content(mediaType = ApiDocs.PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(value = ApiDocs.EX_404_SCORE_ENTRY)))
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
