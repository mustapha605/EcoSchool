package com.awd.schoolclass.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ClassRequest(
        @NotBlank String name,
        @NotBlank String gradeLevel,
        @NotBlank String academicYear,
        @NotNull @Positive Long schoolId) {
}
