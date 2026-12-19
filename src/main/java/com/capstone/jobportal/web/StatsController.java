package com.capstone.jobportal.web;

import com.capstone.jobportal.dto.StatsResponse;
import com.capstone.jobportal.service.StatsService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/employer")
@SecurityRequirement(name = "bearer")
public class StatsController {
    private final StatsService stats;

    public StatsController(StatsService stats) { this.stats = stats; }

    @GetMapping("/stats")
    public StatsResponse stats(@AuthenticationPrincipal Jwt jwt) {
        return stats.forEmployer(Long.valueOf(jwt.getSubject()));
    }
}
