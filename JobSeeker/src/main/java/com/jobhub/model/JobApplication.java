package com.jobhub.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "applications")
public class JobApplication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long jobId;

    @Column(nullable = false)
    private Long seekerId;

    private LocalDateTime appliedDate = LocalDateTime.now();

    @Column(nullable = false)
    private String status = "APPLIED"; // "APPLIED", "UNDER_REVIEW", "SHORTLISTED", "INTERVIEW_SCHEDULED", "REJECTED", "ACCEPTED"

    private String resumePath;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String coverLetter;

    public JobApplication() {
    }

    public JobApplication(Long jobId, Long seekerId, String resumePath, String coverLetter) {
        this.jobId = jobId;
        this.seekerId = seekerId;
        this.resumePath = resumePath;
        this.coverLetter = coverLetter;
        this.appliedDate = LocalDateTime.now();
        this.status = "APPLIED";
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getJobId() {
        return jobId;
    }

    public void setJobId(Long jobId) {
        this.jobId = jobId;
    }

    public Long getSeekerId() {
        return seekerId;
    }

    public void setSeekerId(Long seekerId) {
        this.seekerId = seekerId;
    }

    public LocalDateTime getAppliedDate() {
        return appliedDate;
    }

    public void setAppliedDate(LocalDateTime appliedDate) {
        this.appliedDate = appliedDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getResumePath() {
        return resumePath;
    }

    public void setResumePath(String resumePath) {
        this.resumePath = resumePath;
    }

    public String getCoverLetter() {
        return coverLetter;
    }

    public void setCoverLetter(String coverLetter) {
        this.coverLetter = coverLetter;
    }
}
