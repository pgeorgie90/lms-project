package gr.lms.lms;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    boolean existsByStudentEmailAndCourse(String studentEmail, Course course);

    List<Enrollment> findByStudentEmail(String studentEmail);

    Optional<Enrollment> findByStudentEmailAndCourse(String studentEmail, Course course);

    List<Enrollment> findByCourse(Course course);
}
