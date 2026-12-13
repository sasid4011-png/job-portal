package com.capstone.jobportal.dto;

import jakarta.validation.constraints.*;

public record JobRequest(
        @NotBlank @Size(max = 150) String title,
        @NotBlank @Size(max = 4000) String description,
        @NotBlank @Size(max = 100) String location,
        @PositiveOrZero Integer salary) { }
