package gr.lms.lms;

import gr.lms.lms.dto.CreateCourseRequest;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final CourseCleanupService courseCleanupService;
    private final ActivityLogService activityLogService;

    public CourseService(CourseRepository courseRepository,
                         UserRepository userRepository,
                         CourseCleanupService courseCleanupService,
                         ActivityLogService activityLogService) {
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.courseCleanupService = courseCleanupService;
        this.activityLogService = activityLogService;
    }

    public Course createCourse(CreateCourseRequest req, String creatorEmail) {
        User user = userRepository.findByEmail(creatorEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.INSTRUCTOR) {
            throw new RuntimeException("Only instructors can create courses");
        }

        String safeTitle = req.title == null ? "" : req.title.trim();
        String safeDescription = req.description == null ? "" : req.description.trim();

        if (safeTitle.isBlank()) {
            throw new RuntimeException("Course title is required");
        }

        Course course = new Course(
                safeTitle,
                safeDescription,
                creatorEmail
        );

        if (course.getCreatedAt() == null) {
            course.setCreatedAt(LocalDateTime.now());
        }

        Course saved = courseRepository.save(course);

        activityLogService.log(
                creatorEmail,
                "COURSE_CREATE",
                "Created course: " + saved.getTitle(),
                saved.getTitle()
        );

        return saved;
    }

    public List<Course> findAll() {
        List<Course> courses = courseRepository.findAll();
        courses.sort(Comparator.comparing(
                Course::getCreatedAt,
                Comparator.nullsLast(Comparator.reverseOrder())
        ));
        return courses;
    }

    public List<Course> findCoursesCreatedByInstructor(String instructorEmail) {
        List<Course> courses = courseRepository.findByCreatedByEmail(instructorEmail);
        courses.sort(Comparator.comparing(
                Course::getCreatedAt,
                Comparator.nullsLast(Comparator.reverseOrder())
        ));
        return courses;
    }

    public List<Course> searchCourses(String title, String createdBy, String sort) {
        String safeTitle = title == null ? "" : title.trim();
        String safeCreatedBy = createdBy == null ? "" : createdBy.trim();

        List<Course> result = courseRepository.findByTitleContainingIgnoreCaseAndCreatedByEmailContainingIgnoreCase(
                safeTitle,
                safeCreatedBy
        );

        if (sort == null || sort.isBlank()) {
            sort = "newest";
        }

        switch (sort) {
            case "title_asc":
                result.sort(Comparator.comparing(
                        Course::getTitle,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
                ));
                break;

            case "title_desc":
                result.sort(Comparator.comparing(
                        Course::getTitle,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
                ).reversed());
                break;

            case "oldest":
                result.sort(Comparator.comparing(
                        Course::getCreatedAt,
                        Comparator.nullsLast(Comparator.naturalOrder())
                ));
                break;

            case "newest":
            default:
                result.sort(Comparator.comparing(
                        Course::getCreatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())
                ));
                break;
        }

        return result;
    }

    @Transactional
    public void deleteCourse(Long courseId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.INSTRUCTOR) {
            throw new RuntimeException("Only instructors can delete courses");
        }

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        if (!course.getCreatedByEmail().equals(userEmail)) {
            throw new RuntimeException("You can only delete your own courses");
        }

        String title = course.getTitle();

        courseCleanupService.cleanupCourse(course);
        courseRepository.delete(course);

        activityLogService.log(
                userEmail,
                "COURSE_DELETE",
                "Deleted course: " + title,
                title
        );
    }
}
