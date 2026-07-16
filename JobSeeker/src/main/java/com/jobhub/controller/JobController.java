package com.jobhub.controller;

import com.jobhub.model.Job;
import com.jobhub.model.User;
import com.jobhub.model.Company;
import com.jobhub.service.JobService;
import com.jobhub.service.CompanyService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    @Autowired
    private JobService jobService;

    @Autowired
    private CompanyService companyService;

    @GetMapping
    public ResponseEntity<?> searchJobs(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "location", required = false) String location,
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "category", required = false) String category) {
        
        List<Job> jobs = jobService.searchJobs(keyword, location, type, category);
        
        // Enrich job JSON with company name and company logo
        List<Map<String, Object>> enrichedJobs = new ArrayList<>();
        for (Job job : jobs) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", job.getId());
            map.put("title", job.getTitle());
            map.put("description", job.getDescription());
            map.put("requirements", job.getRequirements());
            map.put("type", job.getType());
            map.put("location", job.getLocation());
            map.put("category", job.getCategory());
            map.put("salaryRange", job.getSalaryRange());
            map.put("postedDate", job.getPostedDate());
            map.put("companyId", job.getCompanyId());
            map.put("active", job.isActive());
            map.put("experience", job.getExperience());
            map.put("skills", job.getSkills());
            
            try {
                Company company = companyService.getCompany(job.getCompanyId());
                map.put("companyName", company.getName());
                map.put("companyLogo", company.getLogo());
            } catch (Exception e) {
                map.put("companyName", "Unknown Company");
                map.put("companyLogo", null);
            }
            enrichedJobs.add(map);
        }
        return ResponseEntity.ok(enrichedJobs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getJob(@PathVariable Long id) {
        try {
            Job job = jobService.getJob(id);
            Map<String, Object> map = new HashMap<>();
            map.put("id", job.getId());
            map.put("title", job.getTitle());
            map.put("description", job.getDescription());
            map.put("requirements", job.getRequirements());
            map.put("type", job.getType());
            map.put("location", job.getLocation());
            map.put("category", job.getCategory());
            map.put("salaryRange", job.getSalaryRange());
            map.put("postedDate", job.getPostedDate());
            map.put("companyId", job.getCompanyId());
            map.put("active", job.isActive());
            map.put("experience", job.getExperience());
            map.put("skills", job.getSkills());

            try {
                Company company = companyService.getCompany(job.getCompanyId());
                map.put("companyName", company.getName());
                map.put("companyLogo", company.getLogo());
                map.put("companyDescription", company.getDescription());
                map.put("companyWebsite", company.getWebsite());
                map.put("companyEmail", company.getEmail());
            } catch (Exception e) {
                map.put("companyName", "Unknown Company");
            }
            return ResponseEntity.ok(map);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<?> createJob(@RequestBody Job job, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"RECRUITER".equals(user.getRole()) || user.getCompanyId() == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized. Recruiters associated with a company can post jobs."));
        }
        
        // Ensure company is approved before they can post jobs
        try {
            Company company = companyService.getCompany(user.getCompanyId());
            if (!"APPROVED".equals(company.getStatus())) {
                return ResponseEntity.status(403).body(Map.of("message", "Your company profile is pending admin approval. You cannot post jobs yet."));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", "Associated company not found."));
        }

        job.setCompanyId(user.getCompanyId());
        Job created = jobService.createJob(job);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateJob(@PathVariable Long id, @RequestBody Job jobDetails, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"RECRUITER".equals(user.getRole())) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        try {
            Job job = jobService.getJob(id);
            if (!job.getCompanyId().equals(user.getCompanyId())) {
                return ResponseEntity.status(401).body(Map.of("message", "Unauthorized to update this job"));
            }
            Job updated = jobService.updateJob(id, jobDetails);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteJob(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        try {
            Job job = jobService.getJob(id);
            if ("ADMIN".equals(user.getRole()) || ("RECRUITER".equals(user.getRole()) && job.getCompanyId().equals(user.getCompanyId()))) {
                jobService.deleteJob(id);
                return ResponseEntity.ok(Map.of("message", "Job deleted successfully"));
            }
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized to delete this job"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/company/{companyId}")
    public ResponseEntity<?> getCompanyJobs(@PathVariable Long companyId) {
        return ResponseEntity.ok(jobService.getJobsByCompany(companyId));
    }

    @PostMapping("/{id}/save")
    public ResponseEntity<?> saveJob(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"JOB_SEEKER".equals(user.getRole())) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        try {
            jobService.saveJob(id, user.getId());
            return ResponseEntity.ok(Map.of("message", "Job saved successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}/unsave")
    public ResponseEntity<?> unsaveJob(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"JOB_SEEKER".equals(user.getRole())) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        try {
            jobService.unsaveJob(id, user.getId());
            return ResponseEntity.ok(Map.of("message", "Job unsaved successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/saved")
    public ResponseEntity<?> getSavedJobs(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"JOB_SEEKER".equals(user.getRole())) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        return ResponseEntity.ok(jobService.getSavedJobs(user.getId()));
    }

    @GetMapping("/{id}/is-saved")
    public ResponseEntity<?> isJobSaved(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"JOB_SEEKER".equals(user.getRole())) {
            return ResponseEntity.ok(Map.of("isSaved", false));
        }
        return ResponseEntity.ok(Map.of("isSaved", jobService.isJobSaved(id, user.getId())));
    }
}
