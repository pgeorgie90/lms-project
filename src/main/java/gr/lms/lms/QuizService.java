package gr.lms.lms;

import gr.lms.lms.dto.CreateQuizQuestionRequest;
import gr.lms.lms.dto.CreateQuizRequest;
import gr.lms.lms.dto.SubmitQuizAnswerRequest;
import gr.lms.lms.dto.SubmitQuizRequest;
import gr.lms.lms.dto.UpdateQuizQuestionRequest;
import gr.lms.lms.dto.UpdateQuizRequest;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class QuizService {

    private final QuizRepository quizRepository;
    private final QuizQuestionRepository quizQuestionRepository;
    private final QuizOptionRepository quizOptionRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ActivityLogService activityLogService;

    public QuizService(QuizRepository quizRepository,
                       QuizQuestionRepository quizQuestionRepository,
                       QuizOptionRepository quizOptionRepository,
                       QuizAttemptRepository quizAttemptRepository,
                       CourseRepository courseRepository,
                       UserRepository userRepository,
                       EnrollmentRepository enrollmentRepository,
                       ActivityLogService activityLogService) {
        this.quizRepository = quizRepository;
        this.quizQuestionRepository = quizQuestionRepository;
        this.quizOptionRepository = quizOptionRepository;
        this.quizAttemptRepository = quizAttemptRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.activityLogService = activityLogService;
    }

    public Quiz createQuiz(Long courseId, CreateQuizRequest req, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.INSTRUCTOR) {
            throw new RuntimeException("Only instructors can create quizzes");
        }

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        if (!course.getCreatedByEmail().equals(userEmail)) {
            throw new RuntimeException("You can only create quizzes in your own courses");
        }

        Quiz quiz = new Quiz(req.title, course);
        Quiz saved = quizRepository.save(quiz);

        activityLogService.log(
                userEmail,
                "QUIZ_CREATE",
                "Created quiz: " + saved.getTitle(),
                course.getTitle()
        );

        return saved;
    }

    public Quiz updateQuiz(Long quizId, UpdateQuizRequest req, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.INSTRUCTOR) {
            throw new RuntimeException("Only instructors can update quizzes");
        }

        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));

        if (!quiz.getCourse().getCreatedByEmail().equals(userEmail)) {
            throw new RuntimeException("You can only update quizzes in your own courses");
        }

        quiz.setTitle(req.title);
        Quiz saved = quizRepository.save(quiz);

        activityLogService.log(
                userEmail,
                "QUIZ_EDIT",
                "Updated quiz: " + saved.getTitle(),
                saved.getCourse().getTitle()
        );

        return saved;
    }

    public void deleteQuiz(Long quizId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.INSTRUCTOR) {
            throw new RuntimeException("Only instructors can delete quizzes");
        }

        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));

        if (!quiz.getCourse().getCreatedByEmail().equals(userEmail)) {
            throw new RuntimeException("You can only delete quizzes in your own courses");
        }

        List<QuizQuestion> questions = quizQuestionRepository.findByQuizId(quizId);
        for (QuizQuestion question : questions) {
            List<QuizOption> options = quizOptionRepository.findByQuestionId(question.getId());
            quizOptionRepository.deleteAll(options);
        }

        quizQuestionRepository.deleteAll(questions);
        quizAttemptRepository.deleteAll(quizAttemptRepository.findByQuizId(quizId));
        quizRepository.delete(quiz);

        activityLogService.log(
                userEmail,
                "QUIZ_DELETE",
                "Deleted quiz: " + quiz.getTitle(),
                quiz.getCourse().getTitle()
        );
    }

    public List<Quiz> getQuizzesByCourse(Long courseId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        if (user.getRole() == Role.ADMIN) {
            return quizRepository.findByCourseId(courseId);
        }

        if (user.getRole() == Role.INSTRUCTOR) {
            if (!course.getCreatedByEmail().equals(userEmail)) {
                throw new RuntimeException("You can only view quizzes of your own courses");
            }
            return quizRepository.findByCourseId(courseId);
        }

        if (user.getRole() == Role.STUDENT) {
            boolean enrolled = enrollmentRepository.existsByStudentEmailAndCourse(userEmail, course);
            if (!enrolled) {
                throw new RuntimeException("You must enroll in the course to view quizzes");
            }
            return quizRepository.findByCourseId(courseId);
        }

        throw new RuntimeException("Access denied");
    }

    public QuizQuestion addQuestion(Long quizId, CreateQuizQuestionRequest req, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.INSTRUCTOR) {
            throw new RuntimeException("Only instructors can add quiz questions");
        }

        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));

        if (!quiz.getCourse().getCreatedByEmail().equals(userEmail)) {
            throw new RuntimeException("You can only add questions to your own quizzes");
        }

        int correctIndex = req.correctOptionIndex == null ? -1 : req.correctOptionIndex;
        if (correctIndex < 1 || correctIndex > 4) {
            throw new RuntimeException("correctOptionIndex must be 1, 2, 3 or 4");
        }

        QuizQuestion question = new QuizQuestion(req.questionText, quiz);
        question = quizQuestionRepository.save(question);

        quizOptionRepository.save(new QuizOption(req.option1, correctIndex == 1, question));
        quizOptionRepository.save(new QuizOption(req.option2, correctIndex == 2, question));
        quizOptionRepository.save(new QuizOption(req.option3, correctIndex == 3, question));
        quizOptionRepository.save(new QuizOption(req.option4, correctIndex == 4, question));

        activityLogService.log(
                userEmail,
                "QUIZ_QUESTION_ADD",
                "Added question to quiz: " + quiz.getTitle(),
                quiz.getCourse().getTitle()
        );

        return question;
    }

    public QuizQuestion updateQuestion(Long questionId, UpdateQuizQuestionRequest req, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.INSTRUCTOR) {
            throw new RuntimeException("Only instructors can update quiz questions");
        }

        QuizQuestion question = quizQuestionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found"));

        Quiz quiz = question.getQuiz();

        if (!quiz.getCourse().getCreatedByEmail().equals(userEmail)) {
            throw new RuntimeException("You can only update questions in your own quizzes");
        }

        int correctIndex = req.correctOptionIndex == null ? -1 : req.correctOptionIndex;
        if (correctIndex < 1 || correctIndex > 4) {
            throw new RuntimeException("correctOptionIndex must be 1, 2, 3 or 4");
        }

        question.setQuestionText(req.questionText);
        QuizQuestion savedQuestion = quizQuestionRepository.save(question);

        List<QuizOption> options = quizOptionRepository.findByQuestionId(questionId);
        if (options.size() != 4) {
            quizOptionRepository.deleteAll(options);

            quizOptionRepository.save(new QuizOption(req.option1, correctIndex == 1, savedQuestion));
            quizOptionRepository.save(new QuizOption(req.option2, correctIndex == 2, savedQuestion));
            quizOptionRepository.save(new QuizOption(req.option3, correctIndex == 3, savedQuestion));
            quizOptionRepository.save(new QuizOption(req.option4, correctIndex == 4, savedQuestion));
        } else {
            options.get(0).setOptionText(req.option1);
            options.get(0).setCorrectOption(correctIndex == 1);

            options.get(1).setOptionText(req.option2);
            options.get(1).setCorrectOption(correctIndex == 2);

            options.get(2).setOptionText(req.option3);
            options.get(2).setCorrectOption(correctIndex == 3);

            options.get(3).setOptionText(req.option4);
            options.get(3).setCorrectOption(correctIndex == 4);

            quizOptionRepository.saveAll(options);
        }

        activityLogService.log(
                userEmail,
                "QUIZ_QUESTION_EDIT",
                "Updated question in quiz: " + quiz.getTitle(),
                quiz.getCourse().getTitle()
        );

        return savedQuestion;
    }

    public void deleteQuestion(Long questionId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.INSTRUCTOR) {
            throw new RuntimeException("Only instructors can delete quiz questions");
        }

        QuizQuestion question = quizQuestionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found"));

        Quiz quiz = question.getQuiz();

        if (!quiz.getCourse().getCreatedByEmail().equals(userEmail)) {
            throw new RuntimeException("You can only delete questions in your own quizzes");
        }

        List<QuizOption> options = quizOptionRepository.findByQuestionId(questionId);
        quizOptionRepository.deleteAll(options);
        quizQuestionRepository.delete(question);

        activityLogService.log(
                userEmail,
                "QUIZ_QUESTION_DELETE",
                "Deleted question from quiz: " + quiz.getTitle(),
                quiz.getCourse().getTitle()
        );
    }

    public QuizDetailsResponse getQuizDetails(Long quizId, String userEmail) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() == Role.STUDENT) {
            boolean enrolled = enrollmentRepository.existsByStudentEmailAndCourse(userEmail, quiz.getCourse());
            if (!enrolled) {
                throw new RuntimeException("You must enroll in the course to view this quiz");
            }
        }

        List<QuizQuestion> questions = quizQuestionRepository.findByQuizId(quizId);
        List<QuestionResponse> questionResponses = new ArrayList<>();

        for (QuizQuestion q : questions) {
            List<QuizOption> options = quizOptionRepository.findByQuestionId(q.getId());
            List<OptionResponse> optionResponses = new ArrayList<>();

            for (QuizOption o : options) {
                boolean showCorrectFlag = user.getRole() == Role.INSTRUCTOR &&
                        quiz.getCourse().getCreatedByEmail().equals(userEmail);

                optionResponses.add(new OptionResponse(
                        o.getId(),
                        o.getOptionText(),
                        showCorrectFlag ? o.isCorrectOption() : null
                ));
            }

            questionResponses.add(new QuestionResponse(
                    q.getId(),
                    q.getQuestionText(),
                    optionResponses
            ));
        }

        return new QuizDetailsResponse(
                quiz.getId(),
                quiz.getTitle(),
                questionResponses
        );
    }

    public QuizAttempt submitQuiz(Long quizId, SubmitQuizRequest req, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.STUDENT) {
            throw new RuntimeException("Only students can submit quizzes");
        }

        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));

        boolean enrolled = enrollmentRepository.existsByStudentEmailAndCourse(userEmail, quiz.getCourse());
        if (!enrolled) {
            throw new RuntimeException("You must enroll in the course before taking the quiz");
        }

        List<QuizQuestion> questions = quizQuestionRepository.findByQuizId(quizId);
        int total = questions.size();
        int score = 0;

        if (req != null && req.answers != null) {
            for (SubmitQuizAnswerRequest answer : req.answers) {
                if (answer == null || answer.questionId == null || answer.selectedOptionId == null) {
                    continue;
                }

                QuizQuestion question = quizQuestionRepository.findById(answer.questionId)
                        .orElse(null);

                if (question == null || !question.getQuiz().getId().equals(quizId)) {
                    continue;
                }

                QuizOption selectedOption = quizOptionRepository.findById(answer.selectedOptionId)
                        .orElse(null);

                if (selectedOption == null || !selectedOption.getQuestion().getId().equals(question.getId())) {
                    continue;
                }

                if (selectedOption.isCorrectOption()) {
                    score++;
                }
            }
        }

        QuizAttempt attempt = new QuizAttempt(
                userEmail,
                score,
                total,
                LocalDateTime.now(),
                quiz
        );

        QuizAttempt saved = quizAttemptRepository.save(attempt);

        activityLogService.log(
                userEmail,
                "QUIZ_SUBMIT",
                "Submitted quiz: " + quiz.getTitle() + " | Score: " + score + "/" + total,
                quiz.getCourse().getTitle()
        );

        return saved;
    }

    public List<QuizAttempt> getQuizAttempts(Long quizId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.INSTRUCTOR) {
            throw new RuntimeException("Only instructors can view quiz attempts");
        }

        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));

        if (!quiz.getCourse().getCreatedByEmail().equals(userEmail)) {
            throw new RuntimeException("You can only view attempts for your own quizzes");
        }

        return quizAttemptRepository.findByQuizId(quizId);
    }

    public record OptionResponse(Long id, String optionText, Boolean correctOption) {}
    public record QuestionResponse(Long id, String questionText, List<OptionResponse> options) {}
    public record QuizDetailsResponse(Long id, String title, List<QuestionResponse> questions) {}
}
