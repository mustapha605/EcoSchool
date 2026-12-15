package com.awd.user.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record UserRequest(@NotBlank @Size(max = 100) String firstName, @NotBlank @Size(max = 100) String lastName,
                          @NotBlank @Email @Size(max = 255) String email, Long schoolId, Long classId,
                          @Size(max = 2048) String avatarUrl) { }
