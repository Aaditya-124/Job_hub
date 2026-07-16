package com.jobhub.config;

import com.jobhub.model.*;
import com.jobhub.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private ResumeRepository resumeRepository;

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

    @Autowired
    private SavedJobRepository savedJobRepository;

    @Override
    public void run(String... args) throws Exception {
        // Create upload folders and mock files so they actually exist for downloads
        createMockFiles();

        // Update profile pictures of existing seeded users if already seeded
        userRepository.findByEmail("admin@jobhub.com").ifPresent(admin -> {
            if ("/uploads/photos/mock_photo_admin.png".equals(admin.getProfilePicture()) || "/uploads/photos/image3.jpg".equals(admin.getProfilePicture())) {
                admin.setProfilePicture("/uploads/photos/image4.jpg");
                userRepository.save(admin);
            }
        });
        userRepository.findByEmail("john@example.com").ifPresent(john -> {
            if ("/uploads/photos/mock_photo_john.png".equals(john.getProfilePicture())) {
                john.setProfilePicture("/uploads/photos/image3.jpg");
                userRepository.save(john);
            }
        });
        userRepository.findByEmail("recruiter@techcorp.com").ifPresent(recruiter -> {
            if ("/uploads/photos/mock_photo_recruiter.png".equals(recruiter.getProfilePicture()) || "/uploads/photos/image3.jpg".equals(recruiter.getProfilePicture())) {
                recruiter.setProfilePicture("/uploads/photos/image5.jpg");
                userRepository.save(recruiter);
            }
        });

        if (userRepository.count() > 0) {
            return; // Data already seeded
        }

        // 1. Seed Categories
        Category catJava = categoryRepository.save(new Category("Software Engineering"));
        Category catFrontend = categoryRepository.save(new Category("Frontend Development"));
        Category catUIUX = categoryRepository.save(new Category("UI/UX Design"));
        Category catDevOps = categoryRepository.save(new Category("DevOps & Cloud"));
        Category catQA = categoryRepository.save(new Category("Quality Assurance"));
        Category catData = categoryRepository.save(new Category("Data Science"));

        // 2. Seed Locations
        locationRepository.save(new Location("Bangalore, India"));
        locationRepository.save(new Location("Hyderabad, India"));
        locationRepository.save(new Location("Pune, India"));
        locationRepository.save(new Location("Chennai, India"));
        locationRepository.save(new Location("Kochi, India"));
        locationRepository.save(new Location("Remote"));

        // 3. Seed Skills
        skillRepository.save(new Skill("Java"));
        skillRepository.save(new Skill("Spring Boot"));
        skillRepository.save(new Skill("MySQL"));
        skillRepository.save(new Skill("JavaScript"));
        skillRepository.save(new Skill("React"));
        skillRepository.save(new Skill("CSS"));
        skillRepository.save(new Skill("Bootstrap"));
        skillRepository.save(new Skill("Docker"));
        skillRepository.save(new Skill("AWS"));
        skillRepository.save(new Skill("Jenkins"));
        skillRepository.save(new Skill("Selenium"));
        skillRepository.save(new Skill("Figma"));

        // 4. Seed Companies
        Company techCorp = companyRepository.save(new Company(
                "TechCorp Inc.",
                "hr@techcorp.com",
                "9876543201",
                "TechCorp Inc. is a global leader in software solutions and consulting, pioneering cloud-native products.",
                "/uploads/logos/mock_logo_techcorp.png",
                "www.techcorp.com",
                "Bangalore, India"
        ));
        techCorp.setStatus("APPROVED");
        companyRepository.save(techCorp);

        Company novus = companyRepository.save(new Company(
                "Novus Tech",
                "jobs@novustech.com",
                "9876543202",
                "Novus Tech is a fast-growing digital transformation agency building next-gen web applications.",
                "/uploads/logos/mock_logo_novus.png",
                "www.novustech.com",
                "Hyderabad, India"
        ));
        novus.setStatus("APPROVED");
        companyRepository.save(novus);

        Company innotech = companyRepository.save(new Company(
                "Innotech Solutions",
                "careers@innotech.com",
                "9876543203",
                "Innotech Solutions develops cutting-edge enterprise platforms for fintech and retail sectors.",
                "/uploads/logos/mock_logo_innotech.png",
                "www.innotech.com",
                "Pune, India"
        ));
        innotech.setStatus("APPROVED");
        companyRepository.save(innotech);

        Company wipro = companyRepository.save(new Company(
                "Wipro",
                "careers@wipro.com",
                "9876543204",
                "Wipro Limited is a leading global information technology, consulting and business process services company.",
                "/uploads/logos/mock_logo_wipro.png",
                "www.wipro.com",
                "Pune, India"
        ));
        wipro.setStatus("APPROVED");
        companyRepository.save(wipro);

        Company infosys = companyRepository.save(new Company(
                "Infosys",
                "careers@infosys.com",
                "9876543205",
                "Infosys is a global leader in next-generation digital services and consulting.",
                "/uploads/logos/mock_logo_infosys.png",
                "www.infosys.com",
                "Chennai, India"
        ));
        infosys.setStatus("APPROVED");
        companyRepository.save(infosys);

        Company startup = companyRepository.save(new Company(
                "StartupCorp",
                "team@startupcorp.com",
                "9876543206",
                "An early-stage startup disrupting the AI space with innovative automation frameworks.",
                "/uploads/logos/mock_logo_startup.png",
                "www.startupcorp.com",
                "Remote"
        ));
        startup.setStatus("PENDING"); // Pending Admin Approval
        companyRepository.save(startup);

        // 5. Seed Users
        // Admin
        User admin = new User("admin@jobhub.com", "password", "Super Admin", "9876543210", "ADMIN");
        admin.setProfilePicture("/uploads/photos/image4.jpg");
        userRepository.save(admin);

        // Recruiter (TechCorp Inc)
        User recruiter = new User("recruiter@techcorp.com", "password", "Robert Smith", "9876543211", "RECRUITER");
        recruiter.setCompanyId(techCorp.getId());
        recruiter.setProfilePicture("/uploads/photos/image5.jpg");
        userRepository.save(recruiter);

        // Seeker (John Doe)
        User seekerJohn = new User("john@example.com", "password", "John Doe", "9876543212", "JOB_SEEKER");
        seekerJohn.setProfilePicture("/uploads/photos/image3.jpg");
        userRepository.save(seekerJohn);

        // Seed Resume for John Doe
        resumeRepository.save(new Resume(
                seekerJohn.getId(),
                "/uploads/resumes/mock_resume_john.pdf",
                "Java, Spring Boot, MySQL, CSS, JavaScript, Bootstrap",
                "Junior Developer at WebSystems (1.5 years) - Assisted in maintaining spring boot backend systems.",
                "B.Tech in Computer Science and Engineering - XYZ University (GPA 8.5)"
        ));

        // Other Seed Candidates (for Recruiter Dashboard applicants list)
        User seekerAlice = userRepository.save(new User("alice@example.com", "password", "Alice Johnson", "9876543213", "JOB_SEEKER"));
        resumeRepository.save(new Resume(seekerAlice.getId(), "/uploads/resumes/mock_resume_alice.pdf", "Java, Spring Boot, MySQL", "Java Developer at AppLogic (3 years)", "B.Tech CSE"));

        User seekerMichael = userRepository.save(new User("michael@example.com", "password", "Michael Brown", "9876543214", "JOB_SEEKER"));
        resumeRepository.save(new Resume(seekerMichael.getId(), "/uploads/resumes/mock_resume_michael.pdf", "React, JavaScript, CSS, HTML", "Frontend Developer at DevDesign (2 years)", "BCA"));

        User seekerDavid = userRepository.save(new User("david@example.com", "password", "David Lee", "9876543215", "JOB_SEEKER"));
        resumeRepository.save(new Resume(seekerDavid.getId(), "/uploads/resumes/mock_resume_david.pdf", "CSS, HTML, Figma, UI/UX", "UI Designer Freelancer (4 years)", "Bachelor of Design"));

        User seekerSophia = userRepository.save(new User("sophia@example.com", "password", "Sophia Wilson", "9876543216", "JOB_SEEKER"));
        resumeRepository.save(new Resume(seekerSophia.getId(), "/uploads/resumes/mock_resume_sophia.pdf", "Docker, AWS, Jenkins, DevOps", "Cloud Engineer at CloudTech (5 years)", "M.Tech Software Systems"));

        User seekerJames = userRepository.save(new User("james@example.com", "password", "James Anderson", "9876543217", "JOB_SEEKER"));
        resumeRepository.save(new Resume(seekerJames.getId(), "/uploads/resumes/mock_resume_james.pdf", "Selenium, TestNG, Java", "QA Automation Engineer at TestSystems (2 years)", "B.Sc Computer Science"));

        // 6. Seed Jobs (under TechCorp - robert)
        Job job1 = jobRepository.save(new Job("Senior Java Developer", "We are looking for a Senior Java Developer to construct robust enterprise applications.", "Required: Java 17+, Spring Boot, JPA, MySQL, Hibernate.", "Full-time", "Bangalore, India", "Software Engineering", "$120k - $150k", techCorp.getId(), "2-4 Yrs", "Java, Spring Boot, MySQL"));
        Job job2 = jobRepository.save(new Job("React Developer", "Build responsive single-page web user interfaces using modern React paradigms.", "Required: React.js, ES6 JavaScript, HTML5/CSS3.", "Full-time", "Remote", "Frontend Development", "$100k - $120k", techCorp.getId(), "2-5 Yrs", "React, JavaScript"));
        Job job3 = jobRepository.save(new Job("UI/UX Designer", "Design user-centric mockups and workflows for our cloud platforms.", "Required: Figma, CSS, Bootstrap, Design Systems.", "Full-time", "Hyderabad, India", "UI/UX Design", "$80k - $105k", techCorp.getId(), "1-3 Yrs", "CSS, Figma"));
        Job job4 = jobRepository.save(new Job("DevOps Engineer", "Pioneer CI/CD automation and manage cloud services infrastructure.", "Required: AWS, Docker, Kubernetes, Jenkins, Linux.", "Full-time", "Pune, India", "DevOps & Cloud", "$130k - $160k", techCorp.getId(), "3-5 Yrs", "Docker, AWS, Jenkins"));
        
        Job job5 = new Job("QA Engineer", "Write robust automated browser test scripts.", "Required: Java, Selenium.", "Full-time", "Chennai, India", "Quality Assurance", "$75k - $90k", techCorp.getId(), "0-2 Yrs", "Selenium, Java");
        job5.setActive(false); // Closed job
        jobRepository.save(job5);

        // Seed jobs under other companies
        jobRepository.save(new Job("Java Developer (Spring Boot)", "Design microservices and cloud backends.", "Required: Spring Boot, Microservices.", "Full-time", "Hyderabad, India", "Software Engineering", "$90k - $120k", novus.getId(), "2-5 Yrs", "Java, Spring Boot"));
        jobRepository.save(new Job("Software Engineer", "Build general web applications and REST APIs.", "Required: Java, Node.js.", "Full-time", "Pune, India", "Software Engineering", "$85k - $110k", innotech.getId(), "1-3 Yrs", "Java, JavaScript"));
        jobRepository.save(new Job("Java Software Developer", "Join our enterprise technology team.", "Required: Java, Core Java.", "Full-time", "Chennai, India", "Software Engineering", "$95k - $125k", infosys.getId(), "2-4 Yrs", "Java, Spring Boot"));
        jobRepository.save(new Job("Associate Developer", "Entry-level development role in digital applications.", "Required: Basic programming logic, Java.", "Full-time", "Kochi, India", "Software Engineering", "$50k - $70k", wipro.getId(), "0-2 Yrs", "Java"));

        // 7. Seed Saved Jobs for John Doe
        savedJobRepository.save(new SavedJob(job1.getId(), seekerJohn.getId()));
        savedJobRepository.save(new SavedJob(job2.getId(), seekerJohn.getId()));

        // 8. Seed Applications
        // John Doe's applications
        jobApplicationRepository.save(new JobApplication(job1.getId(), seekerJohn.getId(), "/uploads/resumes/mock_resume_john.pdf", "I am excited to apply for the Java developer role at TechCorp. I have solid experience with Spring Boot."));
        JobApplication johnApp2 = jobApplicationRepository.save(new JobApplication(job2.getId(), seekerJohn.getId(), "/uploads/resumes/mock_resume_john.pdf", "I am interested in React Development."));
        johnApp2.setStatus("SHORTLISTED");
        jobApplicationRepository.save(johnApp2);

        // Seeder Candidate Applications for TechCorp's jobs (Matches Recruiter Dashboard mockup)
        JobApplication appAlice = new JobApplication(job1.getId(), seekerAlice.getId(), "/uploads/resumes/mock_resume_alice.pdf", "Hi, I am Alice. I have 3 years of experience in Java.");
        appAlice.setStatus("UNDER_REVIEW");
        jobApplicationRepository.save(appAlice);

        JobApplication appMichael = new JobApplication(job2.getId(), seekerMichael.getId(), "/uploads/resumes/mock_resume_michael.pdf", "Hi, I am Michael. I specialize in frontend dev.");
        appMichael.setStatus("SHORTLISTED");
        jobApplicationRepository.save(appMichael);

        JobApplication appDavid = new JobApplication(job3.getId(), seekerDavid.getId(), "/uploads/resumes/mock_resume_david.pdf", "Hi, I am David. Design is my passion.");
        appDavid.setStatus("INTERVIEW_SCHEDULED"); // matching mockup
        jobApplicationRepository.save(appDavid);

        JobApplication appSophia = new JobApplication(job4.getId(), seekerSophia.getId(), "/uploads/resumes/mock_resume_sophia.pdf", "Hi, I am Sophia. DevOps engineer with cloud solutions.");
        appSophia.setStatus("UNDER_REVIEW");
        jobApplicationRepository.save(appSophia);

        JobApplication appJames = new JobApplication(job5.getId(), seekerJames.getId(), "/uploads/resumes/mock_resume_james.pdf", "Hi, I am James. QA Analyst.");
        appJames.setStatus("REJECTED");
        jobApplicationRepository.save(appJames);

        // 9. Seed Feedbacks
        feedbackRepository.save(new Feedback("Emily Davis", "emily.davis@email.com", "Job postings issue", "I saw some expired jobs on the site. Please filter out older job postings."));
        feedbackRepository.save(new Feedback("Sarah Johnson", "sarah.j@email.com", "Great Platform", "I got hired through JobHub! Thank you so much for this amazing platform."));

        // 10. Seed Notifications
        notificationRepository.save(new Notification(seekerJohn.getId(), "Your application for React Developer has been Shortlisted! Check dashboard."));
        notificationRepository.save(new Notification(seekerJohn.getId(), "Welcome to JobHub! Complete your profile to get matched."));
        notificationRepository.save(new Notification(recruiter.getId(), "New candidate Alice Johnson applied for Senior Java Developer."));
    }

    private void createMockFiles() {
        try {
            // Write dummy resume PDFs and logo images
            File dirResumes = new File(java.nio.file.Paths.get(WebMvcConfig.UPLOAD_BASE_DIR, "resumes").toString());
            if (!dirResumes.exists()) dirResumes.mkdirs();
            
            File dirLogos = new File(java.nio.file.Paths.get(WebMvcConfig.UPLOAD_BASE_DIR, "logos").toString());
            if (!dirLogos.exists()) dirLogos.mkdirs();

            File dirPhotos = new File(java.nio.file.Paths.get(WebMvcConfig.UPLOAD_BASE_DIR, "photos").toString());
            if (!dirPhotos.exists()) dirPhotos.mkdirs();

            String[] mockResumes = {"mock_resume_john.pdf", "mock_resume_alice.pdf", "mock_resume_michael.pdf", "mock_resume_david.pdf", "mock_resume_sophia.pdf", "mock_resume_james.pdf"};
            for (String resume : mockResumes) {
                File file = new File(dirResumes, resume);
                if (!file.exists()) {
                    try (FileWriter writer = new FileWriter(file)) {
                        writer.write("This is a mock PDF resume content for test downloads on JobHub portal.");
                    }
                }
            }

            // Create blank image file files just to prevent 404s
            String[] mockLogos = {"mock_logo_techcorp.png", "mock_logo_novus.png", "mock_logo_innotech.png", "mock_logo_wipro.png", "mock_logo_infosys.png", "mock_logo_startup.png"};
            for (String logo : mockLogos) {
                File file = new File(dirLogos, logo);
                if (!file.exists()) {
                    file.createNewFile();
                }
            }

            String[] mockPhotos = {"mock_photo_admin.png", "mock_photo_recruiter.png", "mock_photo_john.png"};
            for (String photo : mockPhotos) {
                File file = new File(dirPhotos, photo);
                if (!file.exists()) {
                    file.createNewFile();
                }
            }
        } catch (Exception e) {
            System.err.println("Could not create mock asset files: " + e.getMessage());
        }
    }
}
