package gr.lms.lms;

import gr.lms.lms.dto.AdminStatsResponse;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class AdminStatsService {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;
    private final AssignmentRepository assignmentRepository;
    private final QuizRepository quizRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final SubmissionRepository submissionRepository;
    private final QuizAttemptRepository quizAttemptRepository;

    public AdminStatsService(UserRepository userRepository,
                             CourseRepository courseRepository,
                             LessonRepository lessonRepository,
                             AssignmentRepository assignmentRepository,
                             QuizRepository quizRepository,
                             EnrollmentRepository enrollmentRepository,
                             SubmissionRepository submissionRepository,
                             QuizAttemptRepository quizAttemptRepository) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.lessonRepository = lessonRepository;
        this.assignmentRepository = assignmentRepository;
        this.quizRepository = quizRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.submissionRepository = submissionRepository;
        this.quizAttemptRepository = quizAttemptRepository;
    }

    public AdminStatsResponse getStats(String adminEmail) {
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new RuntimeException("Admin user not found"));

        if (admin.getRole() != Role.ADMIN) {
            throw new RuntimeException("Only admins can view system statistics");
        }

        AdminStatsResponse res = new AdminStatsResponse();

        List<User> users = userRepository.findAll();
        List<Course> courses = courseRepository.findAll();
        List<Lesson> lessons = lessonRepository.findAll();
        List<Assignment> assignments = assignmentRepository.findAll();
        List<Quiz> quizzes = quizRepository.findAll();
        List<Enrollment> enrollments = enrollmentRepository.findAll();
        List<Submission> submissions = submissionRepository.findAll();
        List<QuizAttempt> attempts = quizAttemptRepository.findAll();

        res.totalUsers = users.size();
        res.totalCourses = courses.size();
        res.totalLessons = lessons.size();
        res.totalAssignments = assignments.size();
        res.totalQuizzes = quizzes.size();
        res.totalEnrollments = enrollments.size();
        res.totalSubmissions = submissions.size();

        for (User user : users) {
            if (user.getRole() == Role.STUDENT) res.totalStudents++;
            if (user.getRole() == Role.INSTRUCTOR) res.totalInstructors++;
            if (user.getRole() == Role.ADMIN) res.totalAdmins++;
        }

        double submissionTotal = 0.0;
        long submissionCount = 0;
        for (Submission s : submissions) {
            if (s.getGrade() != null) {
                submissionTotal += s.getGrade();
                submissionCount++;
            }
        }
        res.averageSubmissionGrade = submissionCount > 0
                ? Math.round((submissionTotal / submissionCount) * 100.0) / 100.0
                : null;

        double quizTotalPercent = 0.0;
        long quizCount = 0;
        for (QuizAttempt a : attempts) {
            if (a.getTotalQuestions() > 0) {
                quizTotalPercent += (a.getScore() * 100.0 / a.getTotalQuestions());
                quizCount++;
            }
        }
        res.averageQuizPercent = quizCount > 0
                ? Math.round((quizTotalPercent / quizCount) * 100.0) / 100.0
                : null;

        Map<String, Long> instructorCourseCounts = new HashMap<>();
        for (Course c : courses) {
            instructorCourseCounts.put(
                    c.getCreatedByEmail(),
                    instructorCourseCounts.getOrDefault(c.getCreatedByEmail(), 0L) + 1
            );
        }

        instructorCourseCounts.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .limit(10)
                .forEach(e -> res.topInstructorsByCourses.add(
                        new AdminStatsResponse.SimpleStatRow(e.getKey(), e.getValue())
                ));

        Map<Long, Long> courseEnrollmentCounts = new HashMap<>();
        for (Enrollment e : enrollments) {
            Long courseId = e.getCourse().getId();
            courseEnrollmentCounts.put(
                    courseId,
                    courseEnrollmentCounts.getOrDefault(courseId, 0L) + 1
            );
        }

        courseEnrollmentCounts.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .limit(10)
                .forEach(e -> {
                    Course course = courseRepository.findById(e.getKey()).orElse(null);
                    String label = course != null ? course.getTitle() : "Course #" + e.getKey();
                    res.topCoursesByEnrollments.add(
                            new AdminStatsResponse.SimpleStatRow(label, e.getValue())
                    );
                });

        return res;
    }
}
