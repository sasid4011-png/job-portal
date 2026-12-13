package com.capstone.jobportal.dto;

import com.capstone.jobportal.domain.Role;

public record AuthResponse(String token, String name, Role role) { }
