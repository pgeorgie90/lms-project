package gr.lms.lms;

import gr.lms.lms.dto.UpdateUserRoleRequest;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final SubmissionRepository submissionRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final CourseCleanupService courseCleanupService;
    private final ActivityLogService activityLogService;

    public AdminService(UserRepository userRepository,
                        CourseRepository courseRepository,
                        EnrollmentRepository enrollmentRepository,
                        SubmissionRepository submissionRepository,
                        QuizAttemptRepository quizAttemptRepository,
                        CourseCleanupService courseCleanupService,
                        ActivityLogService activityLogService) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.submissionRepository = submissionRepository;
        this.quizAttemptRepository = quizAttemptRepository;
        this.courseCleanupService = courseCleanupService;
        this.activityLogService = activityLogService;
    }

    private User getAdmin(String adminEmail) {
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new RuntimeException("Admin user not found"));

        if (admin.getRole() != Role.ADMIN) {
            throw new RuntimeException("Only admins can use this functionality");
        }

        return admin;
    }

    public List<User> getAllUsers(String adminEmail) {
        getAdmin(adminEmail);
        return userRepository.findAll();
    }

    @Transactional
    public User updateUserRole(Long userId, UpdateUserRoleRequest req, String adminEmail) {
        User admin = getAdmin(adminEmail);

        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Target user not found"));

        if (admin.getId().equals(targetUser.getId()) && req.role != Role.ADMIN) {
            throw new RuntimeException("Admin cannot remove their own ADMIN role");
        }

        Role oldRole = targetUser.getRole();
        targetUser.setRole(req.role);
        User saved = userRepository.save(targetUser);

        activityLogService.log(
                adminEmail,
                "ADMIN_ROLE_CHANGE",
                "Changed role of user " + saved.getEmail() + " from " + oldRole.name() + " to " + saved.getRole().name(),
                null
        );

        return saved;
    }

    public List<Course> getAllCourses(String adminEmail) {
        getAdmin(adminEmail);
        return courseRepository.findAll();
    }

    @Transactional
    public void deleteUser(Long userId, String adminEmail) {
        User admin = getAdmin(adminEmail);

        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Target user not found"));

        if (admin.getId().equals(targetUser.getId())) {
            throw new RuntimeException("Admin cannot delete their own account");
        }

        if (targetUser.getRole() == Role.ADMIN) {
            throw new RuntimeException("Deleting ADMIN users is not allowed from this panel");
        }

        String deletedEmail = targetUser.getEmail();

        // Σβήνουμε ΟΛΑ τα student-side δεδομένα
        deleteStudentSideData(targetUser);

        // Σβήνουμε ΟΛΑ τα instructor-side δεδομένα
        deleteInstructorSideData(targetUser);

        // Τελική διαγραφή χρήστη
        userRepository.delete(targetUser);
        userRepository.flush();

        activityLogService.log(
                adminEmail,
                "ADMIN_DELETE_USER",
                "Deleted user account: " + deletedEmail,
                null
        );
    }

    private void deleteStudentSideData(User user) {
        String email = user.getEmail();

        List<Submission> submissions = submissionRepository.findByStudentEmail(email);
        for (Submission submission : submissions) {
            courseCleanupService.deleteSubmissionFileIfExists(submission);
        }

        submissionRepository.deleteAll(submissions);
        quizAttemptRepository.deleteAll(quizAttemptRepository.findByStudentEmail(email));
        enrollmentRepository.deleteAll(enrollmentRepository.findByStudentEmail(email));

        submissionRepository.flush();
        quizAttemptRepository.flush();
        enrollmentRepository.flush();
    }

    private void deleteInstructorSideData(User user) {
        String email = user.getEmail();

        List<Course> createdCourses = courseRepository.findByCreatedByEmail(email);
        for (Course course : createdCourses) {
            courseCleanupService.cleanupCourse(course);
            courseRepository.delete(course);
        }

        courseRepository.flush();
    }
}
