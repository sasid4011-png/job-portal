package com.capstone.jobportal.service;

import com.capstone.jobportal.domain.ApplicationStatus;
import com.capstone.jobportal.domain.JobStatus;
import com.capstone.jobportal.dto.StatsResponse;
import com.capstone.jobportal.repository.JobApplicationRepository;
import com.capstone.jobportal.repository.JobRepository;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class StatsService {
    private final JobRepository jobs;
    private final JobApplicationRepository applications;

    public StatsService(JobRepository jobs, JobApplicationRepository applications) {
        this.jobs = jobs;
        this.applications = applications;
    }

    public StatsResponse forEmployer(Long ownerId) {
        Map<ApplicationStatus, Long> counts = new EnumMap<>(ApplicationStatus.class);
        for (ApplicationStatus s : ApplicationStatus.values()) {
            counts.put(s, 0L);
        }
        for (Object[] row : applications.countByStatusForOwner(ownerId)) {
            counts.put((ApplicationStatus) row[0], (Long) row[1]);
        }
        Map<String, Long> byStatus = new LinkedHashMap<>();
        counts.forEach((k, v) -> byStatus.put(k.name(), v));
        long total = counts.values().stream().mapToLong(Long::longValue).sum();
        return new StatsResponse(jobs.countByCompanyOwnerIdAndStatus(ownerId, JobStatus.OPEN),
                jobs.countByCompanyOwnerIdAndStatus(ownerId, JobStatus.CLOSED), total, byStatus);
    }
}
