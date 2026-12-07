package com.awd.challenge.dto;

/**
 * Copy of the JSON returned by the SCHOOL-CLASS-SERVICE microservice (not a JPA entity:
 * challenge does not own classes, it only reads them through Feign).
 */
public record SchoolClassDto(
        Long id,
        String name,
        String gradeLevel,
        String academicYear,
        Long schoolId,
        int pupilCount
) {
}
