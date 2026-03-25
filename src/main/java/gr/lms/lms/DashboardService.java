package gr.lms.lms;

import gr.lms.lms.dto.DashboardStatsResponse;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final LessonRepository lessonRepository;
    private final AssignmentRepository assignmentRepository;
    private final QuizRepository quizRepository;

    public DashboardService(UserRepository userRepository,
                            CourseRepository courseRepository,
                            EnrollmentRepository enrollmentRepository,
                            LessonRepository lessonRepository,
                            AssignmentRepository assignmentRepository,
                            QuizRepository quizRepository) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.lessonRepository = lessonRepository;
        this.assignmentRepository = assignmentRepository;
        this.quizRepository = quizRepository;
    }

    public DashboardStatsResponse getDashboardStats(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() == Role.INSTRUCTOR) {
            List<Course> myCourses = courseRepository.findByCreatedByEmail(email);

            int totalLessons = 0;
            int totalAssignments = 0;
            int totalQuizzes = 0;

            for (Course c : myCourses) {
                totalLessons += lessonRepository.findByCourseId(c.getId()).size();
                totalAssignments += assignmentRepository.findByCourseId(c.getId()).size();
                totalQuizzes += quizRepository.findByCourseId(c.getId()).size();
            }

            return new DashboardStatsResponse(
                    "INSTRUCTOR",
                    myCourses.size(),
                    totalLessons,
                    totalAssignments,
                    totalQuizzes
            );
        }

        if (user.getRole() == Role.STUDENT) {
            List<Enrollment> enrollments = enrollmentRepository.findByStudentEmail(email);
            List<Course> myCourses = new ArrayList<>();

            for (Enrollment e : enrollments) {
                myCourses.add(e.getCourse());
            }

            int totalLessons = 0;
            int totalAssignments = 0;
            int totalQuizzes = 0;

            for (Course c : myCourses) {
                totalLessons += lessonRepository.findByCourseId(c.getId()).size();
                totalAssignments += assignmentRepository.findByCourseId(c.getId()).size();
                totalQuizzes += quizRepository.findByCourseId(c.getId()).size();
            }

            return new DashboardStatsResponse(
                    "STUDENT",
                    myCourses.size(),
                    totalLessons,
                    totalAssignments,
                    totalQuizzes
            );
        }

        return new DashboardStatsResponse(
                user.getRole().name(),
                0,
                0,
                0,
                0
        );
    }
}
