package com.jobhub.repository;

import com.jobhub.model.SavedJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SavedJobRepository extends JpaRepository<SavedJob, Long> {
    List<SavedJob> findBySeekerId(Long seekerId);
    Optional<SavedJob> findByJobIdAndSeekerId(Long jobId, Long seekerId);
    boolean existsByJobIdAndSeekerId(Long jobId, Long seekerId);
}
