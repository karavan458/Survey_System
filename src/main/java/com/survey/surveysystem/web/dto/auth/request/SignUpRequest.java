package com.survey.surveysystem.web.dto.auth.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record SignUpRequest(
        @NotBlank
        @Email
        String email,
        @NotBlank
        @Size(min = 8, max = 64)
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$")
        String password,
        @NotBlank
        String name,
        @NotNull
        Long departmentId,
        String position,
        @NotNull
        LocalDate hireDate
) {
}
