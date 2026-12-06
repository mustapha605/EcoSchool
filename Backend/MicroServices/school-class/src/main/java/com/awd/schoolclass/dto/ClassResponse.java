package com.awd.schoolclass.dto;

public record ClassResponse(
        Long id,
        String name,
        String gradeLevel,
        String academicYear,
        Long schoolId,
        String teacherId,
        String teacherEmail,
        int pupilCount) {
}
