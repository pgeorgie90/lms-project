package gr.lms.lms;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final CourseService courseService;
    private final ActivityLogService activityLogService;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                             CourseRepository courseRepository,
                             UserRepository userRepository,
                             CourseService courseService,
                             ActivityLogService activityLogService) {
        this.enrollmentRepository = enrollmentRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.courseService = courseService;
        this.activityLogService = activityLogService;
    }

    @Transactional
    public Enrollment enroll(Long courseId, String studentEmail) {
        User user = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.STUDENT) {
            throw new RuntimeException("Only students can enroll in courses");
        }

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        if (enrollmentRepository.existsByStudentEmailAndCourse(studentEmail, course)) {
            throw new RuntimeException("You are already enrolled in this course");
        }

        Enrollment enrollment = new Enrollment(studentEmail, course);
        Enrollment saved = enrollmentRepository.save(enrollment);

        activityLogService.log(
                studentEmail,
                "COURSE_ENROLL",
                "Enrolled in course: " + course.getTitle(),
                course.getTitle()
        );

        return saved;
    }

    public List<Course> getMyCourses(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() == Role.INSTRUCTOR) {
            return courseService.findCoursesCreatedByInstructor(email);
        }

        if (user.getRole() == Role.STUDENT) {
            List<Enrollment> enrollments = enrollmentRepository.findByStudentEmail(email);
            List<Course> courses = new ArrayList<>();

            for (Enrollment e : enrollments) {
                courses.add(e.getCourse());
            }

            return courses;
        }

        return new ArrayList<>();
    }

    @Transactional
    public void unenroll(Long courseId, String studentEmail) {
        User user = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.STUDENT) {
            throw new RuntimeException("Only students can unenroll from courses");
        }

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        Enrollment enrollment = enrollmentRepository.findByStudentEmailAndCourse(studentEmail, course)
                .orElseThrow(() -> new RuntimeException("You are not enrolled in this course"));

        enrollmentRepository.delete(enrollment);

        activityLogService.log(
                studentEmail,
                "COURSE_UNENROLL",
                "Unenrolled from course: " + course.getTitle(),
                course.getTitle()
        );
    }
}
