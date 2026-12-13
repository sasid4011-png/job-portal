package com.capstone.jobportal.web;

import com.capstone.jobportal.dto.*;
import com.capstone.jobportal.service.JobService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jobs")
public class JobController {
    private final JobService jobs;

    public JobController(JobService jobs) { this.jobs = jobs; }

    @GetMapping
    public PageResponse<JobResponse> search(@RequestParam(name = "q", defaultValue = "") String q,
                                            @RequestParam(name = "location", defaultValue = "") String location,
                                            @RequestParam(name = "page", defaultValue = "0") int page,
                                            @RequestParam(name = "size", defaultValue = "10") int size) {
        return jobs.search(q, location, page, size);
    }

    @GetMapping("/{id}")
    public JobResponse get(@PathVariable("id") Long id) {
        return jobs.get(id);
    }

    @GetMapping("/mine")
    @SecurityRequirement(name = "bearer")
    public List<JobResponse> mine(@AuthenticationPrincipal Jwt jwt) {
        return jobs.mine(Long.valueOf(jwt.getSubject()));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirement(name = "bearer")
    public JobResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody JobRequest request) {
        return jobs.create(Long.valueOf(jwt.getSubject()), request);
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearer")
    public JobResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") Long id,
                              @Valid @RequestBody JobRequest request) {
        return jobs.update(Long.valueOf(jwt.getSubject()), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityRequirement(name = "bearer")
    public void close(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") Long id) {
        jobs.close(Long.valueOf(jwt.getSubject()), id);
    }
}
