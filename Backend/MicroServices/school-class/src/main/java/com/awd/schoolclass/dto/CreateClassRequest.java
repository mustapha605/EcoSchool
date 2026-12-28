package com.awd.schoolclass.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateClassRequest(
        @NotBlank String name,
        @NotBlank String gradeLevel,
        @NotBlank String academicYear) {
}
