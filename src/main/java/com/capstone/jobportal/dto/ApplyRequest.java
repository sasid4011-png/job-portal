package com.capstone.jobportal.dto;

import jakarta.validation.constraints.*;

public record ApplyRequest(
        @NotBlank @Size(max = 2000) String coverLetter,
        @NotBlank @Size(max = 300) @Pattern(regexp = "https?://.+", message = "must be an http(s) link") String resumeUrl) { }
