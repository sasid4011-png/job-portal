package com.capstone.jobportal.dto;

import com.capstone.jobportal.domain.ApplicationStatus;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull ApplicationStatus status) { }
