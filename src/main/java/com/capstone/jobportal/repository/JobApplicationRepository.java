package com.capstone.jobportal.repository;

import com.capstone.jobportal.domain.JobApplication;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    boolean existsByJobIdAndCandidateId(Long jobId, Long candidateId);
    List<JobApplication> findByCandidateIdOrderByAppliedAtDesc(Long candidateId);
    List<JobApplication> findByJobIdOrderByAppliedAtDesc(Long jobId);

    @Query("select a.status, count(a) from JobApplication a where a.job.company.owner.id = :ownerId group by a.status")
    List<Object[]> countByStatusForOwner(@Param("ownerId") Long ownerId);
}
