package gr.lms.lms;

import gr.lms.lms.dto.CreateAssignmentRequest;
import gr.lms.lms.dto.GradeSubmissionRequest;
import gr.lms.lms.dto.UpdateAssignmentRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/assignments")
public class AssignmentController {

    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @GetMapping("/course/{courseId}")
    public List<Assignment> getAssignmentsByCourse(@PathVariable Long courseId,
                                                   Authentication auth) {
        String email = auth.getName();
        return assignmentService.getAssignmentsByCourse(courseId, email);
    }

    @PostMapping("/course/{courseId}")
    public Assignment createAssignment(@PathVariable Long courseId,
                                       @Valid @RequestBody CreateAssignmentRequest req,
                                       Authentication auth) {
        String email = auth.getName();
        return assignmentService.createAssignment(courseId, req, email);
    }

    @PutMapping("/{assignmentId}")
    public Assignment updateAssignment(@PathVariable Long assignmentId,
                                       @Valid @RequestBody UpdateAssignmentRequest req,
                                       Authentication auth) {
        String email = auth.getName();
        return assignmentService.updateAssignment(assignmentId, req, email);
    }

    @DeleteMapping("/{assignmentId}")
    public void deleteAssignment(@PathVariable Long assignmentId,
                                 Authentication auth) {
        String email = auth.getName();
        assignmentService.deleteAssignment(assignmentId, email);
    }

    @PostMapping(value = "/{assignmentId}/submit", consumes = {"multipart/form-data"})
    public Submission submitAssignment(@PathVariable Long assignmentId,
                                       @RequestParam(value = "submissionText", required = false) String submissionText,
                                       @RequestParam(value = "file", required = false) MultipartFile file,
                                       Authentication auth) {
        String email = auth.getName();
        return assignmentService.submitAssignment(assignmentId, submissionText, file, email);
    }

    @GetMapping("/{assignmentId}/submissions")
    public List<Submission> getSubmissionsForAssignment(@PathVariable Long assignmentId,
                                                        Authentication auth) {
        String email = auth.getName();
        return assignmentService.getSubmissionsForAssignment(assignmentId, email);
    }

    @PutMapping("/submissions/{submissionId}/grade")
    public Submission gradeSubmission(@PathVariable Long submissionId,
                                      @Valid @RequestBody GradeSubmissionRequest req,
                                      Authentication auth) {
        String email = auth.getName();
        return assignmentService.gradeSubmission(submissionId, req, email);
    }

    @GetMapping("/{assignmentId}/my-submission")
    public Submission getMySubmission(@PathVariable Long assignmentId,
                                      Authentication auth) {
        String email = auth.getName();
        return assignmentService.getMySubmission(assignmentId, email);
    }

    @GetMapping("/submissions/{submissionId}/download")
    public ResponseEntity<Resource> downloadSubmissionFile(@PathVariable Long submissionId,
                                                           Authentication auth) {
        String email = auth.getName();

        Submission submission = assignmentService.getSubmissionById(submissionId);
        Resource resource = assignmentService.downloadSubmissionFile(submissionId, email);

        String fileName = submission.getOriginalFileName() != null
                ? submission.getOriginalFileName()
                : "submission-file";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .body(resource);
    }
}
