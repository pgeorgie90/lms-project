package gr.lms.lms;

import gr.lms.lms.dto.CreateQuizQuestionRequest;
import gr.lms.lms.dto.CreateQuizRequest;
import gr.lms.lms.dto.SubmitQuizRequest;
import gr.lms.lms.dto.UpdateQuizQuestionRequest;
import gr.lms.lms.dto.UpdateQuizRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/quizzes")
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @PostMapping("/course/{courseId}")
    public Quiz createQuiz(@PathVariable Long courseId,
                           @Valid @RequestBody CreateQuizRequest req,
                           Authentication auth) {
        String email = auth.getName();
        return quizService.createQuiz(courseId, req, email);
    }

    @PutMapping("/{quizId}")
    public Quiz updateQuiz(@PathVariable Long quizId,
                           @Valid @RequestBody UpdateQuizRequest req,
                           Authentication auth) {
        String email = auth.getName();
        return quizService.updateQuiz(quizId, req, email);
    }

    @DeleteMapping("/{quizId}")
    public void deleteQuiz(@PathVariable Long quizId,
                           Authentication auth) {
        String email = auth.getName();
        quizService.deleteQuiz(quizId, email);
    }

    @GetMapping("/course/{courseId}")
    public List<Quiz> getQuizzesByCourse(@PathVariable Long courseId,
                                         Authentication auth) {
        String email = auth.getName();
        return quizService.getQuizzesByCourse(courseId, email);
    }

    @PostMapping("/{quizId}/questions")
    public QuizQuestion addQuestion(@PathVariable Long quizId,
                                    @Valid @RequestBody CreateQuizQuestionRequest req,
                                    Authentication auth) {
        String email = auth.getName();
        return quizService.addQuestion(quizId, req, email);
    }

    @PutMapping("/questions/{questionId}")
    public QuizQuestion updateQuestion(@PathVariable Long questionId,
                                       @Valid @RequestBody UpdateQuizQuestionRequest req,
                                       Authentication auth) {
        String email = auth.getName();
        return quizService.updateQuestion(questionId, req, email);
    }

    @DeleteMapping("/questions/{questionId}")
    public void deleteQuestion(@PathVariable Long questionId,
                               Authentication auth) {
        String email = auth.getName();
        quizService.deleteQuestion(questionId, email);
    }

    @GetMapping("/{quizId}")
    public QuizService.QuizDetailsResponse getQuizDetails(@PathVariable Long quizId,
                                                          Authentication auth) {
        String email = auth.getName();
        return quizService.getQuizDetails(quizId, email);
    }

    @PostMapping("/{quizId}/submit")
    public QuizAttempt submitQuiz(@PathVariable Long quizId,
                                  @Valid @RequestBody SubmitQuizRequest req,
                                  Authentication auth) {
        String email = auth.getName();
        return quizService.submitQuiz(quizId, req, email);
    }

    @GetMapping("/{quizId}/attempts")
    public List<QuizAttempt> getQuizAttempts(@PathVariable Long quizId,
                                             Authentication auth) {
        String email = auth.getName();
        return quizService.getQuizAttempts(quizId, email);
    }
}
