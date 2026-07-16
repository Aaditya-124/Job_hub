package com.jobhub.repository;

import com.jobhub.model.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByActiveTrue();
    List<Job> findByCompanyId(Long companyId);
    List<Job> findByCompanyIdAndActive(Long companyId, boolean active);
    long countByActive(boolean active);

    @Query("SELECT j FROM Job j WHERE j.active = true " +
           "AND (:keyword IS NULL OR :keyword = '' OR LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(j.skills) LIKE LOWER(CONCAT('%', :keyword, '%')) OR j.description LIKE CONCAT('%', :keyword, '%'))" +
           "AND (:location IS NULL OR :location = '' OR j.location = :location) " +
           "AND (:type IS NULL OR :type = '' OR j.type = :type) " +
           "AND (:category IS NULL OR :category = '' OR j.category = :category)")
    List<Job> searchJobs(@Param("keyword") String keyword, 
                         @Param("location") String location, 
                         @Param("type") String type, 
                         @Param("category") String category);
}
