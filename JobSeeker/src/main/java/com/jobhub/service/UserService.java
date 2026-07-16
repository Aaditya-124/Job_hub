package com.jobhub.service;

import com.jobhub.model.User;
import com.jobhub.model.Resume;
import com.jobhub.repository.UserRepository;
import com.jobhub.repository.ResumeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ResumeRepository resumeRepository;

    public User register(User user) {
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }
        return userRepository.save(user);
    }

    public User login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("Invalid credentials");
        }
        if (!user.isActive()) {
            throw new RuntimeException("User account is deactivated");
        }
        return user;
    }

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Transactional
    public User updateSeekerProfile(Long id, String fullName, String contactNumber, String profilePicture, 
                                     String skills, String experienceDetails, String educationDetails) {
        User user = findById(id);
        user.setFullName(fullName);
        user.setContactNumber(contactNumber);
        if (profilePicture != null) {
            user.setProfilePicture(profilePicture);
        }
        userRepository.save(user);

        // Update or create resume entry
        Resume resume = resumeRepository.findByUserId(id).orElse(new Resume());
        resume.setUserId(id);
        resume.setSkills(skills);
        resume.setExperienceDetails(experienceDetails);
        resume.setEducationDetails(educationDetails);
        resumeRepository.save(resume);

        return user;
    }

    @Transactional
    public User updateRecruiterProfile(Long id, String fullName, String contactNumber, String profilePicture, Long companyId) {
        User user = findById(id);
        user.setFullName(fullName);
        user.setContactNumber(contactNumber);
        if (profilePicture != null) {
            user.setProfilePicture(profilePicture);
        }
        if (companyId != null) {
            user.setCompanyId(companyId);
        }
        return userRepository.save(user);
    }

    public boolean changePassword(Long id, String oldPassword, String newPassword) {
        User user = findById(id);
        if (!user.getPassword().equals(oldPassword)) {
            return false;
        }
        user.setPassword(newPassword);
        userRepository.save(user);
        return true;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public void setUserActiveStatus(Long id, boolean active) {
        User user = findById(id);
        user.setActive(active);
        userRepository.save(user);
    }
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User not found");
        }
        userRepository.deleteById(id);
    }
}
