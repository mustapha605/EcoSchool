package com.awd.schoolclass.dto;

public record ClassResponse(
        Long id,
        String name,
        String gradeLevel,
        String academicYear,
        Long schoolId,
        int pupilCount) {
}
