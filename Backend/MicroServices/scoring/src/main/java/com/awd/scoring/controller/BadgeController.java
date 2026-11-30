package com.awd.scoring.controller;

import com.awd.scoring.dto.BadgePatchRequest;
import com.awd.scoring.dto.BadgeRequest;
import com.awd.scoring.dto.BadgeResponse;
import com.awd.scoring.service.BadgeService;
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
@RequestMapping("/api/scoring/badges")
@Tag(name = "Badges", description = "Manage the badge catalogue (requiredPoints > 0: given automatically, 0: manual badge)")
public class BadgeController {

    private final BadgeService badgeService;

    public BadgeController(BadgeService badgeService) {
        this.badgeService = badgeService;
    }

    @GetMapping
    @Operation(summary = "List badges", description = "Sorted by requiredPoints.")
    @ApiResponse(responseCode = "200", description = "List of badges")
    public List<BadgeResponse> findAll() {
        return badgeService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a badge by id")
    @ApiResponse(responseCode = "200", description = "Badge found")
    @ApiResponse(responseCode = "404", description = "Badge not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public BadgeResponse findById(@Parameter(description = "Badge id", example = "1") @PathVariable Long id) {
        return badgeService.findById(id);
    }

    @PostMapping
    @Operation(summary = "Create a badge")
    @ApiResponse(responseCode = "201", description = "Badge created")
    @ApiResponse(responseCode = "400", description = "Invalid input",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Code or name already used",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<BadgeResponse> create(@Valid @RequestBody BadgeRequest request) {
        BadgeResponse created = badgeService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a badge", description = "Replaces every field.")
    @ApiResponse(responseCode = "200", description = "Badge updated")
    @ApiResponse(responseCode = "400", description = "Invalid input",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Badge not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Code or name already used",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public BadgeResponse update(@Parameter(description = "Badge id", example = "1") @PathVariable Long id,
                                @Valid @RequestBody BadgeRequest request) {
        return badgeService.update(id, request);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Partially update a badge", description = "Only the fields that are sent are changed.")
    @ApiResponse(responseCode = "200", description = "Badge updated")
    @ApiResponse(responseCode = "400", description = "Invalid input or empty body",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Badge not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Code or name already used",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public BadgeResponse patch(@Parameter(description = "Badge id", example = "1") @PathVariable Long id,
                               @Valid @RequestBody BadgePatchRequest request) {
        return badgeService.patch(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a badge", description = "Only a badge that has never been awarded can be deleted.")
    @ApiResponse(responseCode = "204", description = "Badge deleted")
    @ApiResponse(responseCode = "404", description = "Badge not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Badge already awarded",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<Void> delete(@Parameter(description = "Badge id", example = "1") @PathVariable Long id) {
        badgeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
