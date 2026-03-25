package gr.lms.lms;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {

    List<Submission> findByAssignmentId(Long assignmentId);

    Optional<Submission> findByStudentEmailAndAssignment(String studentEmail, Assignment assignment);

    boolean existsByStudentEmailAndAssignment(String studentEmail, Assignment assignment);

    void deleteByStudentEmail(String studentEmail);

    void deleteByAssignment(Assignment assignment);

    List<Submission> findByStudentEmail(String studentEmail);
}
