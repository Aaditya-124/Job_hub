package com.jobhub.controller;

import com.jobhub.model.Job;
import com.jobhub.model.JobApplication;
import com.jobhub.model.User;
import com.jobhub.model.Resume;
import com.jobhub.model.Company;
import com.jobhub.repository.ResumeRepository;
import com.jobhub.service.ApplicationService;
import com.jobhub.service.JobService;
import com.jobhub.service.UserService;
import com.jobhub.service.CompanyService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    @Autowired
    private ApplicationService applicationService;

    @Autowired
    private JobService jobService;

    @Autowired
    private UserService userService;

    @Autowired
    private CompanyService companyService;

    @Autowired
    private ResumeRepository resumeRepository;

    @PostMapping("/apply")
    public ResponseEntity<?> apply(
            @RequestParam("jobId") Long jobId,
            @RequestParam(value = "coverLetter", required = false) String coverLetter,
            @RequestParam(value = "resume", required = false) MultipartFile file,
            HttpSession session) {
        
        User user = (User) session.getAttribute("user");
        if (user == null || !"JOB_SEEKER".equals(user.getRole())) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized. Only Job Seekers can apply."));
        }

        try {
            String resumePath = null;
            
            // Check if user uploaded a new resume
            if (file != null && !file.isEmpty()) {
                File dir = new File("uploads/resumes");
                if (!dir.exists()) {
                    dir.mkdirs();
                }
                String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
                File dest = new File(dir, fileName);
                file.transferTo(dest.getAbsoluteFile());
                resumePath = "/uploads/resumes/" + fileName;
                
                // Update seeker profile resume record too!
                Resume resume = resumeRepository.findByUserId(user.getId()).orElse(new Resume());
                resume.setUserId(user.getId());
                resume.setResumePath(resumePath);
                resumeRepository.save(resume);
            } else {
                // Try to get resume from seeker profile
                Resume existingResume = resumeRepository.findByUserId(user.getId()).orElse(null);
                if (existingResume == null || existingResume.getResumePath() == null) {
                    return ResponseEntity.badRequest().body(Map.of("message", "Please upload a resume file to apply."));
                }
                resumePath = existingResume.getResumePath();
            }

            JobApplication application = applicationService.apply(jobId, user.getId(), resumePath, coverLetter);
            return ResponseEntity.ok(application);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/seeker")
    public ResponseEntity<?> getSeekerApplications(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"JOB_SEEKER".equals(user.getRole())) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }

        List<JobApplication> apps = applicationService.getSeekerApplications(user.getId());
        List<Map<String, Object>> enriched = new ArrayList<>();
        
        for (JobApplication app : apps) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", app.getId());
            map.put("jobId", app.getJobId());
            map.put("appliedDate", app.getAppliedDate());
            map.put("status", app.getStatus());
            map.put("resumePath", app.getResumePath());
            map.put("coverLetter", app.getCoverLetter());
            
            try {
                Job job = jobService.getJob(app.getJobId());
                map.put("jobTitle", job.getTitle());
                map.put("location", job.getLocation());
                map.put("type", job.getType());
                map.put("salary", job.getSalaryRange());
                
                Company comp = companyService.getCompany(job.getCompanyId());
                map.put("companyName", comp.getName());
                map.put("companyLogo", comp.getLogo());
            } catch (Exception e) {
                map.put("jobTitle", "Unknown Job");
                map.put("companyName", "Unknown Company");
            }
            enriched.add(map);
        }
        
        return ResponseEntity.ok(enriched);
    }

    @GetMapping("/recruiter")
    public ResponseEntity<?> getRecruiterApplications(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"RECRUITER".equals(user.getRole()) || user.getCompanyId() == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }

        List<JobApplication> apps = applicationService.getRecruiterApplications(user.getCompanyId());
        List<Map<String, Object>> enriched = new ArrayList<>();

        for (JobApplication app : apps) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", app.getId());
            map.put("jobId", app.getJobId());
            map.put("appliedDate", app.getAppliedDate());
            map.put("status", app.getStatus());
            map.put("resumePath", app.getResumePath());
            map.put("coverLetter", app.getCoverLetter());
            
            try {
                Job job = jobService.getJob(app.getJobId());
                map.put("jobTitle", job.getTitle());
                
                User seeker = userService.findById(app.getSeekerId());
                map.put("candidateName", seeker.getFullName());
                map.put("candidateEmail", seeker.getEmail());
                map.put("candidateContact", seeker.getContactNumber());
                map.put("candidatePhoto", seeker.getProfilePicture());
                
                // Get candidate skills from resume
                Resume resume = resumeRepository.findByUserId(app.getSeekerId()).orElse(null);
                map.put("candidateSkills", resume != null ? resume.getSkills() : "");
            } catch (Exception e) {
                map.put("jobTitle", "Unknown Job");
                map.put("candidateName", "Unknown Candidate");
            }
            enriched.add(map);
        }
        
        return ResponseEntity.ok(enriched);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long id, 
            @RequestBody Map<String, String> payload, 
            HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"RECRUITER".equals(user.getRole())) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        String status = payload.get("status");
        try {
            JobApplication updated = applicationService.updateApplicationStatus(id, status);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelApplication(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"JOB_SEEKER".equals(user.getRole())) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        try {
            applicationService.cancelApplication(id, user.getId());
            return ResponseEntity.ok(Map.of("message", "Application cancelled successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}
