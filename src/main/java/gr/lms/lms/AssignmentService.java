package gr.lms.lms;

import gr.lms.lms.dto.CreateAssignmentRequest;
import gr.lms.lms.dto.GradeSubmissionRequest;
import gr.lms.lms.dto.UpdateAssignmentRequest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ActivityLogService activityLogService;

    public AssignmentService(AssignmentRepository assignmentRepository,
                             SubmissionRepository submissionRepository,
                             CourseRepository courseRepository,
                             UserRepository userRepository,
                             EnrollmentRepository enrollmentRepository,
                             ActivityLogService activityLogService) {
        this.assignmentRepository = assignmentRepository;
        this.submissionRepository = submissionRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.activityLogService = activityLogService;
    }

    public Assignment createAssignment(Long courseId, CreateAssignmentRequest req, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.INSTRUCTOR) {
            throw new RuntimeException("Only instructors can create assignments");
        }

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        if (!course.getCreatedByEmail().equals(userEmail)) {
            throw new RuntimeException("You can only add assignments to your own courses");
        }

        Assignment assignment = new Assignment(
                req.title,
                req.description,
                req.dueDate,
                course
        );

        Assignment saved = assignmentRepository.save(assignment);

        activityLogService.log(
                userEmail,
                "ASSIGNMENT_CREATE",
                "Created assignment: " + saved.getTitle(),
                course.getTitle()
        );

        return saved;
    }

    public List<Assignment> getAssignmentsByCourse(Long courseId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        if (user.getRole() == Role.ADMIN) {
            return assignmentRepository.findByCourseId(courseId);
        }

        if (user.getRole() == Role.INSTRUCTOR) {
            if (!course.getCreatedByEmail().equals(userEmail)) {
                throw new RuntimeException("You can only view assignments of your own courses");
            }
            return assignmentRepository.findByCourseId(courseId);
        }

        if (user.getRole() == Role.STUDENT) {
            boolean enrolled = enrollmentRepository.existsByStudentEmailAndCourse(userEmail, course);
            if (!enrolled) {
                throw new RuntimeException("You must enroll in the course to view assignments");
            }
            return assignmentRepository.findByCourseId(courseId);
        }

        throw new RuntimeException("Access denied");
    }

    public Submission submitAssignment(Long assignmentId, String submissionText, MultipartFile file, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.STUDENT) {
            throw new RuntimeException("Only students can submit assignments");
        }

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        Course course = assignment.getCourse();

        boolean enrolled = enrollmentRepository.existsByStudentEmailAndCourse(userEmail, course);
        if (!enrolled) {
            throw new RuntimeException("You must enroll in the course before submitting assignments");
        }

        String dueDateString = assignment.getDueDate();
        if (dueDateString != null && !dueDateString.isBlank()) {
            LocalDate dueDate = LocalDate.parse(dueDateString);
            if (dueDate.isBefore(LocalDate.now())) {
                throw new RuntimeException("Deadline has passed. You can no longer submit this assignment");
            }
        }

        boolean textEmpty = submissionText == null || submissionText.trim().isEmpty();
        boolean fileEmpty = file == null || file.isEmpty();

        if (textEmpty && fileEmpty) {
            throw new RuntimeException("You must provide submission text or upload a file");
        }

        Submission existingSubmission = submissionRepository
                .findByStudentEmailAndAssignment(userEmail, assignment)
                .orElse(null);

        if (existingSubmission == null) {
            Submission submission = new Submission(
                    userEmail,
                    textEmpty ? "" : submissionText,
                    LocalDateTime.now(),
                    assignment
            );

            if (!fileEmpty) {
                saveSubmissionFile(submission, file);
            }

            Submission saved = submissionRepository.save(submission);

            activityLogService.log(
                    userEmail,
                    "ASSIGNMENT_SUBMIT",
                    "Submitted assignment: " + assignment.getTitle(),
                    course.getTitle()
            );

            return saved;
        }

        existingSubmission.setSubmissionText(textEmpty ? "" : submissionText);
        existingSubmission.setSubmittedAt(LocalDateTime.now());

        if (!fileEmpty) {
            deleteSubmissionFileIfExists(existingSubmission);
            existingSubmission.setOriginalFileName(null);
            existingSubmission.setStoredFileName(null);
            saveSubmissionFile(existingSubmission, file);
        }

        Submission saved = submissionRepository.save(existingSubmission);

        activityLogService.log(
                userEmail,
                "ASSIGNMENT_RESUBMIT",
                "Resubmitted assignment: " + assignment.getTitle(),
                course.getTitle()
        );

        return saved;
    }

    public List<Submission> getSubmissionsForAssignment(Long assignmentId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.INSTRUCTOR) {
            throw new RuntimeException("Only instructors can view submissions");
        }

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        if (!assignment.getCourse().getCreatedByEmail().equals(userEmail)) {
            throw new RuntimeException("You can only view submissions for your own course assignments");
        }

        return submissionRepository.findByAssignmentId(assignmentId);
    }

    public Assignment updateAssignment(Long assignmentId, UpdateAssignmentRequest req, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.INSTRUCTOR) {
            throw new RuntimeException("Only instructors can update assignments");
        }

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        if (!assignment.getCourse().getCreatedByEmail().equals(userEmail)) {
            throw new RuntimeException("You can only update assignments in your own courses");
        }

        assignment.setTitle(req.title);
        assignment.setDescription(req.description);
        assignment.setDueDate(req.dueDate);

        Assignment saved = assignmentRepository.save(assignment);

        activityLogService.log(
                userEmail,
                "ASSIGNMENT_EDIT",
                "Edited assignment: " + saved.getTitle(),
                saved.getCourse().getTitle()
        );

        return saved;
    }

    public void deleteAssignment(Long assignmentId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.INSTRUCTOR) {
            throw new RuntimeException("Only instructors can delete assignments");
        }

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        if (!assignment.getCourse().getCreatedByEmail().equals(userEmail)) {
            throw new RuntimeException("You can only delete assignments in your own courses");
        }

        String title = assignment.getTitle();
        String courseTitle = assignment.getCourse().getTitle();

        assignmentRepository.delete(assignment);

        activityLogService.log(
                userEmail,
                "ASSIGNMENT_DELETE",
                "Deleted assignment: " + title,
                courseTitle
        );
    }

    public Submission gradeSubmission(Long submissionId, GradeSubmissionRequest req, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.INSTRUCTOR) {
            throw new RuntimeException("Only instructors can grade submissions");
        }

        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new RuntimeException("Submission not found"));

        Assignment assignment = submission.getAssignment();
        Course course = assignment.getCourse();

        if (!course.getCreatedByEmail().equals(userEmail)) {
            throw new RuntimeException("You can only grade submissions in your own courses");
        }

        submission.setGrade(req.grade);
        submission.setFeedback(req.feedback);

        Submission saved = submissionRepository.save(submission);

        activityLogService.log(
                userEmail,
                "SUBMISSION_GRADE",
                "Graded submission for assignment: " + assignment.getTitle() + " | Student: " + submission.getStudentEmail(),
                course.getTitle()
        );

        return saved;
    }

    public Submission getMySubmission(Long assignmentId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.STUDENT) {
            throw new RuntimeException("Only students can view their own submission here");
        }

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        return submissionRepository.findByStudentEmailAndAssignment(userEmail, assignment)
                .orElse(null);
    }

    public Resource downloadSubmissionFile(Long submissionId, String userEmail) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new RuntimeException("Submission not found"));

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        boolean allowed = false;

        if (user.getRole() == Role.STUDENT && submission.getStudentEmail().equals(userEmail)) {
            allowed = true;
        }

        if (user.getRole() == Role.INSTRUCTOR &&
            submission.getAssignment().getCourse().getCreatedByEmail().equals(userEmail)) {
            allowed = true;
        }

        if (user.getRole() == Role.ADMIN) {
            allowed = true;
        }

        if (!allowed) {
            throw new RuntimeException("You are not allowed to download this file");
        }

        if (submission.getStoredFileName() == null || submission.getStoredFileName().isBlank()) {
            throw new RuntimeException("This submission has no uploaded file");
        }

        try {
            Path filePath = Paths.get("uploads", "submissions", submission.getStoredFileName());
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new RuntimeException("File not found");
            }

            return resource;
        } catch (Exception e) {
            throw new RuntimeException("Could not load file");
        }
    }

    public Submission getSubmissionById(Long submissionId) {
        return submissionRepository.findById(submissionId)
                .orElseThrow(() -> new RuntimeException("Submission not found"));
    }

    public void deleteSubmissionFileIfExists(Submission submission) {
        if (submission.getStoredFileName() == null || submission.getStoredFileName().isBlank()) {
            return;
        }

        try {
            Path filePath = Paths.get("uploads", "submissions", submission.getStoredFileName());
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            // ignore
        }
    }

    private void saveSubmissionFile(Submission submission, MultipartFile file) {
        try {
            Path uploadDir = Paths.get("uploads", "submissions");
            Files.createDirectories(uploadDir);

            String originalFileName = file.getOriginalFilename();
            String safeOriginalName = originalFileName == null
                    ? "file"
                    : originalFileName.replaceAll("[^a-zA-Z0-9._-]", "_");

            String storedFileName = UUID.randomUUID() + "_" + safeOriginalName;
            Path targetPath = uploadDir.resolve(storedFileName);

            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            submission.setOriginalFileName(originalFileName);
            submission.setStoredFileName(storedFileName);
        } catch (IOException e) {
            throw new RuntimeException("Could not save uploaded file");
        }
    }
}
