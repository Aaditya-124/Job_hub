package com.jobhub.controller;

import com.jobhub.model.*;
import com.jobhub.service.AdminService;
import com.jobhub.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private UserService userService;

    // Help check if requester is Admin
    private boolean isAdmin(HttpSession session) {
        User user = (User) session.getAttribute("user");
        return user != null && "ADMIN".equals(user.getRole());
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getStats(HttpSession session) {
        if (!isAdmin(session)) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        return ResponseEntity.ok(adminService.getSystemStats());
    }

    @GetMapping("/users")
    public ResponseEntity<?> getUsers(HttpSession session) {
        if (!isAdmin(session)) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PutMapping("/users/{id}/status")
    public ResponseEntity<?> setUserStatus(@PathVariable Long id, @RequestBody Map<String, Boolean> payload, HttpSession session) {
        if (!isAdmin(session)) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        Boolean active = payload.get("active");
        try {
            userService.setUserActiveStatus(id, active != null && active);
            return ResponseEntity.ok(Map.of("message", "User status updated successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // Feedbacks (Submit is public, view/delete is Admin only)
    @PostMapping("/feedbacks")
    public ResponseEntity<?> submitFeedback(@RequestBody Feedback feedback) {
        try {
            Feedback saved = adminService.addFeedback(feedback);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/feedbacks")
    public ResponseEntity<?> getFeedbacks(HttpSession session) {
        if (!isAdmin(session)) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        return ResponseEntity.ok(adminService.getAllFeedbacks());
    }

    @DeleteMapping("/feedbacks/{id}")
    public ResponseEntity<?> deleteFeedback(@PathVariable Long id, HttpSession session) {
        if (!isAdmin(session)) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        try {
            adminService.deleteFeedback(id);
            return ResponseEntity.ok(Map.of("message", "Feedback deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // Categories
    @GetMapping("/categories")
    public ResponseEntity<?> getCategories() {
        return ResponseEntity.ok(adminService.getAllCategories());
    }

    @PostMapping("/categories")
    public ResponseEntity<?> addCategory(@RequestBody Map<String, String> payload, HttpSession session) {
        if (!isAdmin(session)) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        String name = payload.get("name");
        try {
            Category added = adminService.addCategory(name);
            return ResponseEntity.ok(added);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<?> deleteCategory(@PathVariable Long id, HttpSession session) {
        if (!isAdmin(session)) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        try {
            adminService.deleteCategory(id);
            return ResponseEntity.ok(Map.of("message", "Category deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // Locations
    @GetMapping("/locations")
    public ResponseEntity<?> getLocations() {
        return ResponseEntity.ok(adminService.getAllLocations());
    }

    @PostMapping("/locations")
    public ResponseEntity<?> addLocation(@RequestBody Map<String, String> payload, HttpSession session) {
        if (!isAdmin(session)) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        String name = payload.get("name");
        try {
            Location added = adminService.addLocation(name);
            return ResponseEntity.ok(added);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/locations/{id}")
    public ResponseEntity<?> deleteLocation(@PathVariable Long id, HttpSession session) {
        if (!isAdmin(session)) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        try {
            adminService.deleteLocation(id);
            return ResponseEntity.ok(Map.of("message", "Location deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // Skills
    @GetMapping("/skills")
    public ResponseEntity<?> getSkills() {
        return ResponseEntity.ok(adminService.getAllSkills());
    }

    @PostMapping("/skills")
    public ResponseEntity<?> addSkill(@RequestBody Map<String, String> payload, HttpSession session) {
        if (!isAdmin(session)) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        String name = payload.get("name");
        try {
            Skill added = adminService.addSkill(name);
            return ResponseEntity.ok(added);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/skills/{id}")
    public ResponseEntity<?> deleteSkill(@PathVariable Long id, HttpSession session) {
        if (!isAdmin(session)) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        try {
            adminService.deleteSkill(id);
            return ResponseEntity.ok(Map.of("message", "Skill deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // Notifications (View notifications for logged-in user, send is Admin)
    @GetMapping("/notifications")
    public ResponseEntity<?> getNotifications(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        return ResponseEntity.ok(adminService.getUserNotifications(user.getId()));
    }

    @GetMapping("/notifications/unread")
    public ResponseEntity<?> getUnreadNotifications(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        return ResponseEntity.ok(Map.of(
            "unreadCount", adminService.getUnreadCount(user.getId()),
            "notifications", adminService.getUnreadNotifications(user.getId())
        ));
    }

    @PostMapping("/notifications")
    public ResponseEntity<?> sendNotification(@RequestBody Map<String, Object> payload, HttpSession session) {
        if (!isAdmin(session)) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        Object userIdObj = payload.get("userId");
        String message = (String) payload.get("message");
        if (userIdObj == null || message == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Missing userId or message"));
        }
        
        Long userId = Long.valueOf(userIdObj.toString());
        try {
            Notification sent = adminService.sendNotification(userId, message);
            return ResponseEntity.ok(sent);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/notifications/{id}/read")
    public ResponseEntity<?> markNotificationRead(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        try {
            adminService.markNotificationRead(id);
            return ResponseEntity.ok(Map.of("message", "Notification marked as read"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}
