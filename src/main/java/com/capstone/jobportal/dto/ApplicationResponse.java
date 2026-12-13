package com.capstone.jobportal.dto;

import com.capstone.jobportal.domain.ApplicationStatus;
import com.capstone.jobportal.domain.JobApplication;
import java.time.Instant;

public record ApplicationResponse(Long id, Long jobId, String jobTitle, String company,
                                  String candidateName, String candidateEmail, String coverLetter,
                                  String resumeUrl, ApplicationStatus status, Instant appliedAt) {
    public static ApplicationResponse from(JobApplication a) {
        return new ApplicationResponse(a.getId(), a.getJob().getId(), a.getJob().getTitle(),
                a.getJob().getCompany().getName(), a.getCandidate().getName(), a.getCandidate().getEmail(),
                a.getCoverLetter(), a.getResumeUrl(), a.getStatus(), a.getAppliedAt());
    }
}
