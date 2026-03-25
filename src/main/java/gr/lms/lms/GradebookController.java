package gr.lms.lms;

import gr.lms.lms.dto.CourseGradebookResponse;
import gr.lms.lms.dto.StudentCourseGradeResponse;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/gradebook")
public class GradebookController {

    private final GradebookService gradebookService;

    public GradebookController(GradebookService gradebookService) {
        this.gradebookService = gradebookService;
    }

    @GetMapping("/course/{courseId}")
    public CourseGradebookResponse getCourseGradebook(@PathVariable Long courseId,
                                                      Authentication auth) {
        String email = auth.getName();
        return gradebookService.getCourseGradebook(courseId, email);
    }

    @GetMapping("/me")
    public List<StudentCourseGradeResponse> getMyGrades(Authentication auth) {
        String email = auth.getName();
        return gradebookService.getMyGrades(email);
    }
}
