package com.capstone.jobportal.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "jobs")
public class Job {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;
    private String title;
    private String description;
    private String location;
    private Integer salary;
    @Enumerated(EnumType.STRING)
    private JobStatus status = JobStatus.OPEN;
    private Instant createdAt = Instant.now();

    protected Job() { }

    public Job(Company company, String title, String description, String location, Integer salary) {
        this.company = company;
        update(title, description, location, salary);
    }

    public void update(String title, String description, String location, Integer salary) {
        this.title = title;
        this.description = description;
        this.location = location;
        this.salary = salary;
    }

    public void close() { this.status = JobStatus.CLOSED; }

    public boolean isOwnedBy(Long userId) { return company.getOwner().getId().equals(userId); }

    public Long getId() { return id; }
    public Company getCompany() { return company; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public Integer getSalary() { return salary; }
    public JobStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
