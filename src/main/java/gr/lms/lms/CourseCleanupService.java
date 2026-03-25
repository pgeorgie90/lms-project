package gr.lms.lms;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CourseCleanupService {

    private final AnnouncementRepository announcementRepository;
    private final LessonRepository lessonRepository;
    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;
    private final QuizRepository quizRepository;
    private final QuizQuestionRepository quizQuestionRepository;
    private final QuizOptionRepository quizOptionRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final LessonService lessonService;

    public CourseCleanupService(AnnouncementRepository announcementRepository,
                                LessonRepository lessonRepository,
                                AssignmentRepository assignmentRepository,
                                SubmissionRepository submissionRepository,
                                QuizRepository quizRepository,
                                QuizQuestionRepository quizQuestionRepository,
                                QuizOptionRepository quizOptionRepository,
                                QuizAttemptRepository quizAttemptRepository,
                                EnrollmentRepository enrollmentRepository,
                                LessonService lessonService) {
        this.announcementRepository = announcementRepository;
        this.lessonRepository = lessonRepository;
        this.assignmentRepository = assignmentRepository;
        this.submissionRepository = submissionRepository;
        this.quizRepository = quizRepository;
        this.quizQuestionRepository = quizQuestionRepository;
        this.quizOptionRepository = quizOptionRepository;
        this.quizAttemptRepository = quizAttemptRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.lessonService = lessonService;
    }

    public void cleanupCourse(Course course) {
        announcementRepository.deleteAll(
                announcementRepository.findByCourseIdOrderByCreatedAtDesc(course.getId())
        );

        List<Lesson> lessons = lessonRepository.findByCourseId(course.getId());
        for (Lesson lesson : lessons) {
            lessonService.deleteLessonFileIfExists(lesson);
        }
        lessonRepository.deleteAll(lessons);

        List<Assignment> assignments = assignmentRepository.findByCourseId(course.getId());
        for (Assignment assignment : assignments) {
            List<Submission> submissions = submissionRepository.findByAssignmentId(assignment.getId());
            submissionRepository.deleteAll(submissions);
        }
        assignmentRepository.deleteAll(assignments);

        List<Quiz> quizzes = quizRepository.findByCourseId(course.getId());
        for (Quiz quiz : quizzes) {
            List<QuizQuestion> questions = quizQuestionRepository.findByQuizId(quiz.getId());
            for (QuizQuestion question : questions) {
                List<QuizOption> options = quizOptionRepository.findByQuestionId(question.getId());
                quizOptionRepository.deleteAll(options);
            }
            quizQuestionRepository.deleteAll(questions);
            quizAttemptRepository.deleteByQuiz(quiz);
        }
        quizRepository.deleteAll(quizzes);

        enrollmentRepository.deleteAll(enrollmentRepository.findByCourse(course));
    }

    public void deleteSubmissionFileIfExists(Submission submission) {
        if (submission.getStoredFileName() == null || submission.getStoredFileName().isBlank()) {
            return;
        }

        try {
            java.nio.file.Path filePath = java.nio.file.Paths.get("uploads", "submissions", submission.getStoredFileName());
            java.nio.file.Files.deleteIfExists(filePath);
        } catch (Exception e) {
            // ignore
        }
    }
}
