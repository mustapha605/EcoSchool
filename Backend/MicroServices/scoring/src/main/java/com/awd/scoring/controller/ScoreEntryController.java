package com.awd.scoring.controller;

import com.awd.scoring.dto.PageResponse;
import com.awd.scoring.dto.ScoreEntryRequest;
import com.awd.scoring.dto.ScoreEntryResponse;
import com.awd.scoring.entity.SourceType;
import com.awd.scoring.service.ScoreEntryService;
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
@RequestMapping("/api/scoring/score-entries")
@Tag(name = "Score entries", description = "History of points (no PUT/PATCH: an entry is never modified, "
        + "delete it and record a new one to fix a mistake)")
public class ScoreEntryController {

    private final ScoreEntryService scoreEntryService;

    public ScoreEntryController(ScoreEntryService scoreEntryService) {
        this.scoreEntryService = scoreEntryService;
    }

    @GetMapping
    @Operation(summary = "List score entries", description = "All filters are optional; newest entries first.")
    @ApiResponse(responseCode = "200", description = "One page of score entries")
    @ApiResponse(responseCode = "400", description = "Invalid parameter",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public PageResponse<ScoreEntryResponse> search(
            @Parameter(description = "Only this pupil") @RequestParam(required = false) String pupilId,
            @Parameter(description = "Only this class") @RequestParam(required = false) String classId,
            @Parameter(description = "Only this source") @RequestParam(required = false) SourceType sourceType,
            @Parameter(description = "Page number, starts at 1") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "Page size, 1 to 100") @RequestParam(defaultValue = "20") int size) {
        return scoreEntryService.search(pupilId, classId, sourceType, page, size);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a score entry by id")
    @ApiResponse(responseCode = "200", description = "Score entry found")
    @ApiResponse(responseCode = "404", description = "Score entry not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ScoreEntryResponse findById(@Parameter(description = "Score entry id", example = "1") @PathVariable Long id) {
        return scoreEntryService.findById(id);
    }

    @PostMapping
    @Operation(summary = "Record points", description = "Called by MS2 (SUBMISSION) and MS3 (QUIZ). "
            + "The badges reached by the pupil's new total are then awarded automatically.")
    @ApiResponse(responseCode = "201", description = "Points recorded")
    @ApiResponse(responseCode = "400", description = "Invalid input",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "This event (sourceType + sourceId) is already recorded",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<ScoreEntryResponse> create(@Valid @RequestBody ScoreEntryRequest request) {
        ScoreEntryResponse created = scoreEntryService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a score entry", description = "Badges already earned are kept.")
    @ApiResponse(responseCode = "204", description = "Score entry deleted")
    @ApiResponse(responseCode = "404", description = "Score entry not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<Void> delete(@Parameter(description = "Score entry id", example = "1") @PathVariable Long id) {
        scoreEntryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
