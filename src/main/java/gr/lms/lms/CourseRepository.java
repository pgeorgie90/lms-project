package gr.lms.lms;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByCreatedByEmail(String createdByEmail);

    List<Course> findByTitleContainingIgnoreCase(String title);

    List<Course> findByCreatedByEmailContainingIgnoreCase(String createdByEmail);

    List<Course> findByTitleContainingIgnoreCaseAndCreatedByEmailContainingIgnoreCase(String title, String createdByEmail);
}
