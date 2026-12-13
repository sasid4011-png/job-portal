package com.capstone.jobportal.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "applications")
public class JobApplication {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id")
    private Job job;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id")
    private User candidate;
    private String coverLetter;
    private String resumeUrl;
    @Enumerated(EnumType.STRING)
    private ApplicationStatus status = ApplicationStatus.APPLIED;
    private Instant appliedAt = Instant.now();

    protected JobApplication() { }

    public JobApplication(Job job, User candidate, String coverLetter, String resumeUrl) {
        this.job = job;
        this.candidate = candidate;
        this.coverLetter = coverLetter;
        this.resumeUrl = resumeUrl;
    }

    public void changeStatus(ApplicationStatus status) { this.status = status; }

    public Long getId() { return id; }
    public Job getJob() { return job; }
    public User getCandidate() { return candidate; }
    public String getCoverLetter() { return coverLetter; }
    public String getResumeUrl() { return resumeUrl; }
    public ApplicationStatus getStatus() { return status; }
    public Instant getAppliedAt() { return appliedAt; }
}
