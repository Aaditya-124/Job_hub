package com.jobhub.controller;

import com.jobhub.config.WebMvcConfig;
import com.jobhub.model.Company;
import com.jobhub.model.User;
import com.jobhub.service.CompanyService;
import com.jobhub.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    @Autowired
    private CompanyService companyService;

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public ResponseEntity<?> registerCompany(@RequestBody Company company, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"RECRUITER".equals(user.getRole())) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized. Only Recruiters can register companies."));
        }
        try {
            Company registered = companyService.registerCompany(company);
            // Link company to current user
            userService.updateRecruiterProfile(user.getId(), user.getFullName(), user.getContactNumber(), user.getProfilePicture(), registered.getId());
            return ResponseEntity.ok(registered);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getCompany(@PathVariable Long id) {
        try {
            Company company = companyService.getCompany(id);
            return ResponseEntity.ok(company);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCompany(@PathVariable Long id, @RequestBody Company companyDetails, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"RECRUITER".equals(user.getRole()) || !id.equals(user.getCompanyId())) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        try {
            Company updated = companyService.updateCompany(id, companyDetails);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/upload-logo")
    public ResponseEntity<?> uploadLogo(@RequestParam("logo") MultipartFile file, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"RECRUITER".equals(user.getRole()) || user.getCompanyId() == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "File is empty"));
        }
        try {
            File dir = new File(Paths.get(WebMvcConfig.UPLOAD_BASE_DIR, "logos").toString());
            if (!dir.exists()) {
                dir.mkdirs();
            }
            String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            File dest = new File(dir, fileName);
            file.transferTo(dest.getAbsoluteFile());

            String logoUrl = "/uploads/logos/" + fileName;
            
            Company company = companyService.getCompany(user.getCompanyId());
            company.setLogo(logoUrl);
            companyService.updateCompany(company.getId(), company);

            return ResponseEntity.ok(Map.of("logoUrl", logoUrl));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body(Map.of("message", "Failed to upload file: " + e.getMessage()));
        }
    }

    @GetMapping("/pending")
    public ResponseEntity<?> getPendingCompanies(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        return ResponseEntity.ok(companyService.getPendingCompanies());
    }

    @GetMapping
    public ResponseEntity<?> getAllCompanies() {
        return ResponseEntity.ok(companyService.getAllCompanies());
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<?> approveCompany(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        try {
            Company approved = companyService.approveCompany(id);
            return ResponseEntity.ok(approved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<?> rejectCompany(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        try {
            Company rejected = companyService.rejectCompany(id);
            return ResponseEntity.ok(rejected);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}
