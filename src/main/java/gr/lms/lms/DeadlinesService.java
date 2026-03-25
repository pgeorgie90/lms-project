package gr.lms.lms;

import gr.lms.lms.dto.UpcomingDeadlineResponse;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class DeadlinesService {

    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final AssignmentRepository assignmentRepository;

    public DeadlinesService(UserRepository userRepository,
                            EnrollmentRepository enrollmentRepository,
                            CourseRepository courseRepository,
                            AssignmentRepository assignmentRepository) {
        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.courseRepository = courseRepository;
        this.assignmentRepository = assignmentRepository;
    }

    public List<UpcomingDeadlineResponse> getMyDeadlines(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Course> courses = new ArrayList<>();

        if (user.getRole() == Role.STUDENT) {
            List<Enrollment> enrollments = enrollmentRepository.findByStudentEmail(userEmail);
            for (Enrollment e : enrollments) {
                courses.add(e.getCourse());
            }
        } else if (user.getRole() == Role.INSTRUCTOR) {
            courses = courseRepository.findByCreatedByEmail(userEmail);
        } else if (user.getRole() == Role.ADMIN) {
            courses = courseRepository.findAll();
        }

        return buildDeadlines(courses);
    }

    private List<UpcomingDeadlineResponse> buildDeadlines(List<Course> courses) {
        LocalDate today = LocalDate.now();
        List<UpcomingDeadlineResponse> result = new ArrayList<>();

        for (Course course : courses) {
            List<Assignment> assignments = assignmentRepository.findByCourseId(course.getId());

            for (Assignment assignment : assignments) {
                UpcomingDeadlineResponse row = new UpcomingDeadlineResponse();
                row.courseId = course.getId();
                row.courseTitle = course.getTitle();
                row.assignmentId = assignment.getId();
                row.assignmentTitle = assignment.getTitle();
                row.dueDate = assignment.getDueDate();

                LocalDate parsedDueDate = parseFlexibleDate(assignment.getDueDate());

                if (parsedDueDate == null) {
                    if (assignment.getDueDate() == null || assignment.getDueDate().isBlank()) {
                        row.status = "NO_DUE_DATE";
                    } else {
                        row.status = "INVALID_DATE_FORMAT";
                    }
                    row.daysLeft = 0;
                } else {
                    long days = ChronoUnit.DAYS.between(today, parsedDueDate);
                    row.daysLeft = days;

                    if (days < 0) {
                        row.status = "OVERDUE";
                    } else if (days == 0) {
                        row.status = "DUE_TODAY";
                    } else {
                        row.status = "UPCOMING";
                    }
                }

                result.add(row);
            }
        }

        result.sort((a, b) -> {
            LocalDate da = parseFlexibleDate(a.dueDate);
            LocalDate db = parseFlexibleDate(b.dueDate);

            if (da == null && db == null) return 0;
            if (da == null) return 1;
            if (db == null) return -1;
            return da.compareTo(db);
        });

        return result;
    }

    private LocalDate parseFlexibleDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        List<DateTimeFormatter> formatters = List.of(
                DateTimeFormatter.ofPattern("yyyy-MM-dd"),
                DateTimeFormatter.ofPattern("dd/MM/yyyy"),
                DateTimeFormatter.ofPattern("d/M/yyyy")
        );

        for (DateTimeFormatter formatter : formatters) {
            try {
                return LocalDate.parse(value.trim(), formatter);
            } catch (DateTimeParseException ignored) {
            }
        }

        return null;
    }
}