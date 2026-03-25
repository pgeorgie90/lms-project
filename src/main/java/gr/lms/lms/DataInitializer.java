package gr.lms.lms;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CourseRepository courseRepository;

    public DataInitializer(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Override
    public void run(String... args) {
        List<Course> courses = courseRepository.findAll();
        boolean changed = false;

        for (Course course : courses) {
            if (course.getCreatedAt() == null) {
                course.setCreatedAt(LocalDateTime.now());
                changed = true;
            }
        }

        if (changed) {
            courseRepository.saveAll(courses);
        }
    }
}
