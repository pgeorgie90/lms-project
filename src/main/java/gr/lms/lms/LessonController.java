package gr.lms.lms;

import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/lessons")
public class LessonController {

    private final LessonService lessonService;

    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @GetMapping("/course/{courseId}")
    public List<Lesson> getLessonsByCourse(@PathVariable Long courseId) {
        return lessonService.getLessonsByCourse(courseId);
    }

    @PostMapping(value = "/course/{courseId}", consumes = {"multipart/form-data"})
    public Lesson createLesson(@PathVariable Long courseId,
                               @RequestParam("title") String title,
                               @RequestParam(value = "content", required = false) String content,
                               @RequestParam(value = "file", required = false) MultipartFile file,
                               Authentication auth) {
        String email = auth.getName();
        return lessonService.createLesson(courseId, title, content, file, email);
    }

    @PutMapping(value = "/{lessonId}", consumes = {"multipart/form-data"})
    public Lesson updateLesson(@PathVariable Long lessonId,
                               @RequestParam("title") String title,
                               @RequestParam(value = "content", required = false) String content,
                               @RequestParam(value = "file", required = false) MultipartFile file,
                               @RequestParam(value = "removeFile", required = false, defaultValue = "false") boolean removeFile,
                               Authentication auth) {
        String email = auth.getName();
        return lessonService.updateLesson(lessonId, title, content, file, removeFile, email);
    }

    @DeleteMapping("/{lessonId}")
    public void deleteLesson(@PathVariable Long lessonId, Authentication auth) {
        String email = auth.getName();
        lessonService.deleteLesson(lessonId, email);
    }

    @GetMapping("/{lessonId}/download")
    public ResponseEntity<Resource> downloadLessonFile(@PathVariable Long lessonId,
                                                       Authentication auth) {
        String email = auth.getName();

        Lesson lesson = lessonService.getLessonById(lessonId);
        Resource resource = lessonService.downloadLessonFile(lessonId, email);

        String fileName = lesson.getOriginalFileName() != null
                ? lesson.getOriginalFileName()
                : "lesson-file";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .body(resource);
    }
}
