package com.awd.scoring.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "One page of results (page starts at 1)")
public record PageResponse<T>(

        List<T> content,

        @Schema(example = "1")
        int page,

        @Schema(example = "20")
        int size,

        @Schema(example = "9")
        long totalElements,

        @Schema(example = "1")
        int totalPages
) {
}
