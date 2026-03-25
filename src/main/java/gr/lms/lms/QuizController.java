package gr.lms.lms;

import gr.lms.lms.dto.CreateQuizQuestionRequest;
import gr.lms.lms.dto.CreateQuizRequest;
import gr.lms.lms.dto.SubmitQuizRequest;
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
