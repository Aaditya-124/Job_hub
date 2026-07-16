package com.jobhub.service;

import com.jobhub.model.Job;
import com.jobhub.model.JobApplication;
import com.jobhub.repository.JobApplicationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ApplicationService {

    @Autowired
    private JobApplicationRepository jobApplicationRepository;

    @Autowired
    private JobService jobService;

    @Autowired
    private UserService userService;

    public JobApplication apply(Long jobId, Long seekerId, String resumePath, String coverLetter) {
        if (jobApplicationRepository.existsByJobIdAndSeekerId(jobId, seekerId)) {
            throw new RuntimeException("You have already applied for this job");
        }
        JobApplication app = new JobApplication(jobId, seekerId, resumePath, coverLetter);
        return jobApplicationRepository.save(app);
    }

    public List<JobApplication> getSeekerApplications(Long seekerId) {
        return jobApplicationRepository.findBySeekerId(seekerId);
    }

    public List<JobApplication> getRecruiterApplications(Long companyId) {
        List<Job> companyJobs = jobService.getJobsByCompany(companyId);
        if (companyJobs.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> jobIds = companyJobs.stream().map(Job::getId).collect(Collectors.toList());
        return jobApplicationRepository.findByJobIdIn(jobIds);
    }

    public JobApplication updateApplicationStatus(Long applicationId, String status) {
        JobApplication app = jobApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));
        app.setStatus(status);
        return jobApplicationRepository.save(app);
    }

    public void cancelApplication(Long applicationId, Long seekerId) {
        JobApplication app = jobApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));
        if (!app.getSeekerId().equals(seekerId)) {
            throw new RuntimeException("Unauthorized action");
        }
        jobApplicationRepository.delete(app);
    }
}
