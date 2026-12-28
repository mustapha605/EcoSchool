package com.awd.schoolclass.dto;

import jakarta.validation.constraints.NotBlank;

public record AssignTeacherRequest(@NotBlank String teacherId) {
}
