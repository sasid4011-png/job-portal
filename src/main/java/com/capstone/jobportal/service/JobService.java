package com.capstone.jobportal.service;

import com.capstone.jobportal.domain.*;
import com.capstone.jobportal.dto.*;
import com.capstone.jobportal.exception.ApiException;
import com.capstone.jobportal.repository.*;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class JobService {
    private final JobRepository jobs;
    private final CompanyRepository companies;

    public JobService(JobRepository jobs, CompanyRepository companies) {
        this.jobs = jobs;
        this.companies = companies;
    }

    public PageResponse<JobResponse> search(String q, String location, int page, int size) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Job> result = jobs.search(JobStatus.OPEN, q.trim(), location.trim(), pageable);
        return new PageResponse<>(result.getContent().stream().map(JobResponse::from).toList(),
                result.getNumber(), result.getTotalPages(), result.getTotalElements());
    }

    public JobResponse get(Long id) {
        return JobResponse.from(find(id));
    }

    public List<JobResponse> mine(Long userId) {
        return jobs.findByCompanyOwnerIdOrderByCreatedAtDesc(userId).stream().map(JobResponse::from).toList();
    }

    @Transactional
    public JobResponse create(Long userId, JobRequest r) {
        Company company = companies.findByOwnerId(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "No company for this account"));
        return JobResponse.from(jobs.save(
                new Job(company, r.title(), r.description(), r.location(), r.salary())));
    }

    @Transactional
    public JobResponse update(Long userId, Long jobId, JobRequest r) {
        Job job = owned(userId, jobId);
        job.update(r.title(), r.description(), r.location(), r.salary());
        return JobResponse.from(job);
    }

    /** Jobs are closed rather than deleted, so application history is kept. */
    @Transactional
    public void close(Long userId, Long jobId) {
        owned(userId, jobId).close();
    }

    public Job find(Long id) {
        return jobs.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Job not found"));
    }

    public Job owned(Long userId, Long jobId) {
        Job job = find(jobId);
        if (!job.isOwnedBy(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This job belongs to another employer");
        }
        return job;
    }
}
