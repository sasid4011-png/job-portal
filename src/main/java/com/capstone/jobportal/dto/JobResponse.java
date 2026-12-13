package com.capstone.jobportal.dto;

import com.capstone.jobportal.domain.Job;
import com.capstone.jobportal.domain.JobStatus;
import java.time.Instant;

public record JobResponse(Long id, String title, String company, String description,
                          String location, Integer salary, JobStatus status, Instant createdAt) {
    public static JobResponse from(Job j) {
        return new JobResponse(j.getId(), j.getTitle(), j.getCompany().getName(), j.getDescription(),
                j.getLocation(), j.getSalary(), j.getStatus(), j.getCreatedAt());
    }
}
