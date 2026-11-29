package tn.esprit.ecoschool.scoring.dto;

import java.util.List;

/** Paginated list. page starts at 1. */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages) {
}
