package com.capstone.jobportal.web;

import com.capstone.jobportal.dto.*;
import com.capstone.jobportal.service.ApplicationService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "bearer")
public class ApplicationController {
    private final ApplicationService applications;

    public ApplicationController(ApplicationService applications) { this.applications = applications; }

    @PostMapping("/jobs/{jobId}/applications")
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse apply(@AuthenticationPrincipal Jwt jwt, @PathVariable("jobId") Long jobId,
                                     @Valid @RequestBody ApplyRequest request) {
        return applications.apply(Long.valueOf(jwt.getSubject()), jobId, request);
    }

    @GetMapping("/applications/mine")
    public List<ApplicationResponse> mine(@AuthenticationPrincipal Jwt jwt) {
        return applications.mine(Long.valueOf(jwt.getSubject()));
    }

    @DeleteMapping("/applications/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void withdraw(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") Long id) {
        applications.withdraw(Long.valueOf(jwt.getSubject()), id);
    }

    @GetMapping("/jobs/{jobId}/applications/received")
    public List<ApplicationResponse> received(@AuthenticationPrincipal Jwt jwt,
                                              @PathVariable("jobId") Long jobId) {
        return applications.forJob(Long.valueOf(jwt.getSubject()), jobId);
    }

    @PatchMapping("/applications/{id}/status")
    public ApplicationResponse changeStatus(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") Long id,
                                            @Valid @RequestBody StatusRequest request) {
        return applications.changeStatus(Long.valueOf(jwt.getSubject()), id, request.status());
    }
}
