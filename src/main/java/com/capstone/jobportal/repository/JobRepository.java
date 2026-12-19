package com.capstone.jobportal.repository;

import com.capstone.jobportal.domain.Job;
import com.capstone.jobportal.domain.JobStatus;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JobRepository extends JpaRepository<Job, Long> {

    @Query("""
            select j from Job j
            where j.status = :status
              and (lower(j.title) like lower(concat('%', :q, '%'))
                   or lower(j.company.name) like lower(concat('%', :q, '%')))
              and lower(j.location) like lower(concat('%', :location, '%'))
            """)
    Page<Job> search(@Param("status") JobStatus status, @Param("q") String q,
                     @Param("location") String location, Pageable pageable);

    List<Job> findByCompanyOwnerIdOrderByCreatedAtDesc(Long ownerId);

    long countByCompanyOwnerIdAndStatus(Long ownerId, JobStatus status);
}
