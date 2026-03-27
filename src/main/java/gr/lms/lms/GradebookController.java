package gr.lms.lms;

import gr.lms.lms.dto.CourseGradebookResponse;
import gr.lms.lms.dto.StudentCourseGradeResponse;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/gradebook")
public class GradebookController {

    private final GradebookService gradebookService;
    private final GradebookPdfService gradebookPdfService;

    public GradebookController(GradebookService gradebookService,
                               GradebookPdfService gradebookPdfService) {
        this.gradebookService = gradebookService;
        this.gradebookPdfService = gradebookPdfService;
    }

    @GetMapping("/course/{courseId}")
    public CourseGradebookResponse getCourseGradebook(@PathVariable Long courseId,
                                                      Authentication auth) {
        String email = auth.getName();
        return gradebookService.getCourseGradebook(courseId, email);
    }

    @GetMapping("/me")
    public List<StudentCourseGradeResponse> getMyGrades(Authentication auth) {
        String email = auth.getName();
        return gradebookService.getMyGrades(email);
    }

    @GetMapping("/course/{courseId}/export-pdf")
    public ResponseEntity<byte[]> exportCourseGradebookPdf(@PathVariable Long courseId,
                                                           Authentication auth) {
        String email = auth.getName();
        byte[] pdfBytes = gradebookPdfService.generateCourseGradebookPdf(courseId, email);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"gradebook-course-" + courseId + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}
