package gr.lms.lms;

import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping("/{courseId}")
    public Enrollment enroll(@PathVariable Long courseId, Authentication auth) {
        String email = auth.getName();
        return enrollmentService.enroll(courseId, email);
    }

    @GetMapping("/my-courses")
    public List<Course> myCourses(Authentication auth) {
        String email = auth.getName();
        return enrollmentService.getMyCourses(email);
    }

    @DeleteMapping("/{courseId}")
    public String unenroll(@PathVariable Long courseId, Authentication auth) {
        String email = auth.getName();
        enrollmentService.unenroll(courseId, email);
        return "Unenrolled successfully";
    }
}
