package com.awd.quiz.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Pupil representation returned by school-class-service")
public record PupilClientResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        Long classId,
        boolean active
) {
}
