package com.awd.schoolclass.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CreateSchoolRequest(
        @NotBlank String name,
        String city,
        String postalCode,
        String country,
        String principalEmail) {
}
