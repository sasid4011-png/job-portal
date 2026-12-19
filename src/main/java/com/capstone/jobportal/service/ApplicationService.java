package com.capstone.jobportal.service;

import com.capstone.jobportal.domain.*;
import com.capstone.jobportal.dto.*;
import com.capstone.jobportal.exception.ApiException;
import com.capstone.jobportal.repository.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ApplicationService {
    private final JobApplicationRepository applications;
    private final UserRepository users;
    private final JobService jobService;

    public ApplicationService(JobApplicationRepository applications, UserRepository users,
                              JobService jobService) {
        this.applications = applications;
        this.users = users;
        this.jobService = jobService;
    }

    @Transactional
    public ApplicationResponse apply(Long candidateId, Long jobId, ApplyRequest r) {
        Job job = jobService.find(jobId);
        if (job.getStatus() != JobStatus.OPEN) {
            throw new ApiException(HttpStatus.CONFLICT, "This job is closed");
        }
        if (applications.existsByJobIdAndCandidateId(jobId, candidateId)) {
            throw new ApiException(HttpStatus.CONFLICT, "You have already applied to this job");
        }
        User candidate = users.findById(candidateId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Account not found"));
        return ApplicationResponse.from(applications.save(
                new JobApplication(job, candidate, r.coverLetter(), r.resumeUrl())));
    }

    public List<ApplicationResponse> mine(Long candidateId) {
        return applications.findByCandidateIdOrderByAppliedAtDesc(candidateId).stream()
                .map(ApplicationResponse::from).toList();
    }

    /** A candidate can take back an application until the employer has acted on it. */
    @Transactional
    public void withdraw(Long candidateId, Long applicationId) {
        JobApplication application = applications.findById(applicationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Application not found"));
        if (!application.getCandidate().getId().equals(candidateId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This application belongs to another candidate");
        }
        if (application.getStatus() != ApplicationStatus.APPLIED) {
            throw new ApiException(HttpStatus.CONFLICT, "The employer has already acted on this application");
        }
        applications.delete(application);
    }

    public List<ApplicationResponse> forJob(Long employerId, Long jobId) {
        jobService.owned(employerId, jobId);
        return applications.findByJobIdOrderByAppliedAtDesc(jobId).stream()
                .map(ApplicationResponse::from).toList();
    }

    @Transactional
    public ApplicationResponse changeStatus(Long employerId, Long applicationId, ApplicationStatus status) {
        JobApplication application = applications.findById(applicationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Application not found"));
        if (!application.getJob().isOwnedBy(employerId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This application belongs to another employer");
        }
        if (application.getStatus() == ApplicationStatus.HIRED || application.getStatus() == ApplicationStatus.REJECTED) {
            throw new ApiException(HttpStatus.CONFLICT, "A final decision was already made on this application");
        }
        application.changeStatus(status);
        return ApplicationResponse.from(application);
    }
}
