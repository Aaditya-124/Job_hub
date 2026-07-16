package com.jobhub.repository;

import com.jobhub.model.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    List<JobApplication> findBySeekerId(Long seekerId);
    List<JobApplication> findByJobId(Long jobId);
    List<JobApplication> findByJobIdIn(List<Long> jobIds);
    boolean existsByJobIdAndSeekerId(Long jobId, Long seekerId);
    long countByStatus(String status);
}
