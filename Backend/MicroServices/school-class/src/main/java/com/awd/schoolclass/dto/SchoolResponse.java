package com.awd.schoolclass.dto;

import java.time.LocalDate;

public record SchoolResponse(
        Long id,
        String name,
        String city,
        String postalCode,
        String country,
        String principalEmail,
        LocalDate registeredAt,
        int classCount) {
}
