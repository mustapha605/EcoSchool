package com.awd.schoolclass.event;

import java.time.Instant;

public record PupilEnrolledEvent(
        String eventType,
        Long pupilId,
        String pupilName,
        String pupilEmail,
        Long classId,
        String className,
        String teacherId,
        String teacherEmail,
        Instant occurredAt) {
}
