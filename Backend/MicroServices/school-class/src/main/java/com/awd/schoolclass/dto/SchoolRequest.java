package com.awd.schoolclass.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record SchoolRequest(
        @NotBlank String name,
        String city,
        String postalCode,
        String country,
        @Email String principalEmail) {
}
