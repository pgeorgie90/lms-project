package gr.lms.lms;

import gr.lms.lms.dto.CourseGradebookResponse;
import gr.lms.lms.dto.GradebookStudentRowResponse;
import gr.lms.lms.dto.StudentCourseGradeResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class GradebookService {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;
    private final QuizRepository quizRepository;
    private final QuizAttemptRepository quizAttemptRepository;

    public GradebookService(UserRepository userRepository,
                            CourseRepository courseRepository,
                            EnrollmentRepository enrollmentRepository,
                            AssignmentRepository assignmentRepository,
                            SubmissionRepository submissionRepository,
                            QuizRepository quizRepository,
                            QuizAttemptRepository quizAttemptRepository) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.assignmentRepository = assignmentRepository;
        this.submissionRepository = submissionRepository;
        this.quizRepository = quizRepository;
        this.quizAttemptRepository = quizAttemptRepository;
    }

    public CourseGradebookResponse getCourseGradebook(Long courseId, String userEmail) {
        User instructor = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (instructor.getRole() != Role.INSTRUCTOR) {
            throw new RuntimeException("Only instructors can view course gradebook");
        }

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        if (!course.getCreatedByEmail().equals(userEmail)) {
            throw new RuntimeException("You can only view gradebook for your own courses");
        }

        List<Assignment> assignments = assignmentRepository.findByCourseId(courseId);
        List<Quiz> quizzes = quizRepository.findByCourseId(courseId);
        List<Enrollment> enrollments = enrollmentRepository.findByCourse(course);

        CourseGradebookResponse response = new CourseGradebookResponse();
        response.courseId = course.getId();
        response.courseTitle = course.getTitle();

        for (Assignment assignment : assignments) {
            response.assignmentTitles.add(assignment.getTitle());
        }

        for (Quiz quiz : quizzes) {
            response.quizTitles.add(quiz.getTitle());
        }

        for (Enrollment enrollment : enrollments) {
            String studentEmail = enrollment.getStudentEmail();

            User student = userRepository.findByEmail(studentEmail).orElse(null);
            String studentFullName = student != null ? student.getFullName() : studentEmail;

            GradebookStudentRowResponse row = new GradebookStudentRowResponse(studentEmail, studentFullName);

            double totalAssignment = 0.0;
            int countAssignment = 0;

            double totalQuiz = 0.0;
            int countQuiz = 0;

            for (Assignment assignment : assignments) {
                Optional<Submission> submissionOpt =
                        submissionRepository.findByStudentEmailAndAssignment(studentEmail, assignment);

                if (submissionOpt.isPresent()) {
                    Submission submission = submissionOpt.get();
                    if (submission.getGrade() != null) {
                        row.assignmentGrades.put(assignment.getTitle(), submission.getGrade() + "/100");
                        totalAssignment += submission.getGrade();
                        countAssignment++;
                    } else {
                        row.assignmentGrades.put(assignment.getTitle(), "Not graded");
                    }
                } else {
                    row.assignmentGrades.put(assignment.getTitle(), "No submission");
                }
            }

            for (Quiz quiz : quizzes) {
                List<QuizAttempt> attempts = quizAttemptRepository.findByQuizId(quiz.getId());

                QuizAttempt bestAttempt = null;
                for (QuizAttempt attempt : attempts) {
                    if (studentEmail.equals(attempt.getStudentEmail())) {
                        if (bestAttempt == null || attempt.getScore() > bestAttempt.getScore()) {
                            bestAttempt = attempt;
                        }
                    }
                }

                if (bestAttempt != null) {
                    double percent = bestAttempt.getTotalQuestions() > 0
                            ? (bestAttempt.getScore() * 100.0) / bestAttempt.getTotalQuestions()
                            : 0.0;

                    percent = Math.round(percent * 100.0) / 100.0;

                    row.quizScores.put(quiz.getTitle(), percent + "/100");
                    totalQuiz += percent;
                    countQuiz++;
                } else {
                    row.quizScores.put(quiz.getTitle(), "No attempt");
                }
            }

            row.averageAssignments = countAssignment > 0
                    ? Math.round((totalAssignment / countAssignment) * 100.0) / 100.0
                    : null;

            row.averageQuizzes = countQuiz > 0
                    ? Math.round((totalQuiz / countQuiz) * 100.0) / 100.0
                    : null;

            response.students.add(row);
        }

        return response;
    }

    public List<StudentCourseGradeResponse> getMyGrades(String userEmail) {
        User student = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (student.getRole() != Role.STUDENT) {
            throw new RuntimeException("Only students can view personal grades here");
        }

        List<Enrollment> enrollments = enrollmentRepository.findByStudentEmail(userEmail);
        List<StudentCourseGradeResponse> result = new ArrayList<>();

        for (Enrollment enrollment : enrollments) {
            Course course = enrollment.getCourse();
            List<Assignment> assignments = assignmentRepository.findByCourseId(course.getId());
            List<Quiz> quizzes = quizRepository.findByCourseId(course.getId());

            StudentCourseGradeResponse row = new StudentCourseGradeResponse();
            row.courseId = course.getId();
            row.courseTitle = course.getTitle();

            double totalAssignment = 0.0;
            int countAssignment = 0;

            double totalQuiz = 0.0;
            int countQuiz = 0;

            for (Assignment assignment : assignments) {
                Optional<Submission> submissionOpt =
                        submissionRepository.findByStudentEmailAndAssignment(userEmail, assignment);

                if (submissionOpt.isPresent()) {
                    Submission submission = submissionOpt.get();
                    if (submission.getGrade() != null) {
                        row.assignmentGrades.put(assignment.getTitle(), submission.getGrade() + "/100");
                        totalAssignment += submission.getGrade();
                        countAssignment++;
                    } else {
                        row.assignmentGrades.put(assignment.getTitle(), "Not graded");
                    }
                } else {
                    row.assignmentGrades.put(assignment.getTitle(), "No submission");
                }
            }

            for (Quiz quiz : quizzes) {
                List<QuizAttempt> attempts = quizAttemptRepository.findByQuizId(quiz.getId());

                QuizAttempt bestAttempt = null;
                for (QuizAttempt attempt : attempts) {
                    if (userEmail.equals(attempt.getStudentEmail())) {
                        if (bestAttempt == null || attempt.getScore() > bestAttempt.getScore()) {
                            bestAttempt = attempt;
                        }
                    }
                }

                if (bestAttempt != null) {
                    double percent = bestAttempt.getTotalQuestions() > 0
                            ? (bestAttempt.getScore() * 100.0) / bestAttempt.getTotalQuestions()
                            : 0.0;

                    percent = Math.round(percent * 100.0) / 100.0;

                    row.quizScores.put(quiz.getTitle(), percent + "/100");
                    totalQuiz += percent;
                    countQuiz++;
                } else {
                    row.quizScores.put(quiz.getTitle(), "No attempt");
                }
            }

            row.averageAssignments = countAssignment > 0
                    ? Math.round((totalAssignment / countAssignment) * 100.0) / 100.0
                    : null;

            row.averageQuizzes = countQuiz > 0
                    ? Math.round((totalQuiz / countQuiz) * 100.0) / 100.0
                    : null;

            result.add(row);
        }

        return result;
    }
}
