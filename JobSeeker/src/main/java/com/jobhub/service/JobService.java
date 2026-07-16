package com.jobhub.service;

import com.jobhub.model.Job;
import com.jobhub.model.SavedJob;
import com.jobhub.repository.JobRepository;
import com.jobhub.repository.SavedJobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class JobService {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private SavedJobRepository savedJobRepository;

    public Job createJob(Job job) {
        return jobRepository.save(job);
    }

    public Job getJob(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found"));
    }

    public Job updateJob(Long id, Job details) {
        Job job = getJob(id);
        job.setTitle(details.getTitle());
        job.setDescription(details.getDescription());
        job.setRequirements(details.getRequirements());
        job.setType(details.getType());
        job.setLocation(details.getLocation());
        job.setCategory(details.getCategory());
        job.setSalaryRange(details.getSalaryRange());
        job.setExperience(details.getExperience());
        job.setSkills(details.getSkills());
        job.setActive(details.isActive());
        return jobRepository.save(job);
    }

    public void deleteJob(Long id) {
        jobRepository.deleteById(id);
    }

    public List<Job> getAllActiveJobs() {
        return jobRepository.findByActiveTrue();
    }

    public List<Job> getJobsByCompany(Long companyId) {
        return jobRepository.findByCompanyId(companyId);
    }

    public List<Job> getJobsByCompanyAndActive(Long companyId, boolean active) {
        return jobRepository.findByCompanyIdAndActive(companyId, active);
    }

    public List<Job> searchJobs(String keyword, String location, String type, String category) {
        return jobRepository.searchJobs(keyword, location, type, category);
    }

    public SavedJob saveJob(Long jobId, Long seekerId) {
        if (savedJobRepository.existsByJobIdAndSeekerId(jobId, seekerId)) {
            throw new RuntimeException("Job is already saved");
        }
        return savedJobRepository.save(new SavedJob(jobId, seekerId));
    }

    public void unsaveJob(Long jobId, Long seekerId) {
        SavedJob savedJob = savedJobRepository.findByJobIdAndSeekerId(jobId, seekerId)
                .orElseThrow(() -> new RuntimeException("Saved job not found"));
        savedJobRepository.delete(savedJob);
    }

    public List<Job> getSavedJobs(Long seekerId) {
        List<SavedJob> savedList = savedJobRepository.findBySeekerId(seekerId);
        List<Job> jobs = new ArrayList<>();
        for (SavedJob sj : savedList) {
            jobRepository.findById(sj.getJobId()).ifPresent(jobs::add);
        }
        return jobs;
    }

    public boolean isJobSaved(Long jobId, Long seekerId) {
        return savedJobRepository.existsByJobIdAndSeekerId(jobId, seekerId);
    }
}
