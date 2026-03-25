package gr.lms.lms;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    List<QuizAttempt> findByQuizId(Long quizId);
    List<QuizAttempt> findByStudentEmail(String studentEmail);

    void deleteByStudentEmail(String studentEmail);
    void deleteByQuiz(Quiz quiz);
}
