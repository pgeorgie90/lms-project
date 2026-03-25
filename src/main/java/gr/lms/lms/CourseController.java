package gr.lms.lms;

import gr.lms.lms.dto.CreateCourseRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;
    private final CourseRepository courseRepository;

    public CourseController(CourseService courseService, CourseRepository courseRepository) {
        this.courseService = courseService;
        this.courseRepository = courseRepository;
    }

    @GetMapping
    public List<Course> getAllCourses(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String createdBy,
            @RequestParam(required = false) String sort
    ) {
        return courseService.searchCourses(title, createdBy, sort);
    }

    @GetMapping("/{id}")
    public Course getCourseById(@PathVariable Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found"));
    }

    @PostMapping
    public Course createCourse(@Valid @RequestBody CreateCourseRequest req, Authentication auth) {
        String email = auth.getName();
        return courseService.createCourse(req, email);
    }

    @DeleteMapping("/{id}")
    public String deleteCourse(@PathVariable Long id, Authentication auth) {
        String email = auth.getName();
        courseService.deleteCourse(id, email);
        return "Course deleted successfully";
    }
}
