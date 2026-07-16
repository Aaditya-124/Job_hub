package com.jobhub.service;

import com.jobhub.model.*;
import com.jobhub.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private JobApplicationRepository jobApplicationRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    // Dashboard statistics
    public Map<String, Object> getSystemStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("totalSeekers", userRepository.countByRole("JOB_SEEKER"));
        stats.put("totalRecruiters", userRepository.countByRole("RECRUITER"));
        stats.put("totalCompanies", companyRepository.count());
        stats.put("approvedCompanies", companyRepository.countByStatus("APPROVED"));
        stats.put("pendingCompanies", companyRepository.countByStatus("PENDING"));
        stats.put("totalJobs", jobRepository.count());
        stats.put("activeJobs", jobRepository.countByActive(true));
        stats.put("totalApplications", jobApplicationRepository.count());
        
        // Status breakdown
        stats.put("appliedCount", jobApplicationRepository.countByStatus("APPLIED"));
        stats.put("underReviewCount", jobApplicationRepository.countByStatus("UNDER_REVIEW"));
        stats.put("shortlistedCount", jobApplicationRepository.countByStatus("SHORTLISTED"));
        stats.put("interviewScheduledCount", jobApplicationRepository.countByStatus("INTERVIEW_SCHEDULED"));
        stats.put("rejectedCount", jobApplicationRepository.countByStatus("REJECTED"));
        stats.put("acceptedCount", jobApplicationRepository.countByStatus("ACCEPTED"));
        
        return stats;
    }

    // Categories
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Category addCategory(String name) {
        if (categoryRepository.findByName(name).isPresent()) {
            throw new RuntimeException("Category already exists");
        }
        return categoryRepository.save(new Category(name));
    }

    public void deleteCategory(Long id) {
        categoryRepository.deleteById(id);
    }

    // Locations
    public List<Location> getAllLocations() {
        return locationRepository.findAll();
    }

    public Location addLocation(String name) {
        if (locationRepository.findByName(name).isPresent()) {
            throw new RuntimeException("Location already exists");
        }
        return locationRepository.save(new Location(name));
    }

    public void deleteLocation(Long id) {
        locationRepository.deleteById(id);
    }

    // Skills
    public List<Skill> getAllSkills() {
        return skillRepository.findAll();
    }

    public Skill addSkill(String name) {
        if (skillRepository.findByName(name).isPresent()) {
            throw new RuntimeException("Skill already exists");
        }
        return skillRepository.save(new Skill(name));
    }

    public void deleteSkill(Long id) {
        skillRepository.deleteById(id);
    }

    // Feedback
    public List<Feedback> getAllFeedbacks() {
        return feedbackRepository.findAll();
    }

    public Feedback addFeedback(Feedback feedback) {
        return feedbackRepository.save(feedback);
    }

    public void deleteFeedback(Long id) {
        feedbackRepository.deleteById(id);
    }

    // Notifications
    public List<Notification> getUserNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderBySentAtDesc(userId);
    }

    public List<Notification> getUnreadNotifications(Long userId) {
        return notificationRepository.findByUserIdAndReadStatusFalseOrderBySentAtDesc(userId);
    }

    public Notification sendNotification(Long userId, String message) {
        return notificationRepository.save(new Notification(userId, message));
    }

    public void markNotificationRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        notification.setReadStatus(true);
        notificationRepository.save(notification);
    }

    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndReadStatusFalse(userId);
    }
}
