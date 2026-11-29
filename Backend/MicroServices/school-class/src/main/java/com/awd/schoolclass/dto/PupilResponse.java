package com.awd.schoolclass.dto;

public record PupilResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        Long classId,
        boolean active) {
}
