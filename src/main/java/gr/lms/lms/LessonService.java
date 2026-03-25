package gr.lms.lms;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class LessonService {

    private final LessonRepository lessonRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ActivityLogService activityLogService;

    public LessonService(LessonRepository lessonRepository,
                         CourseRepository courseRepository,
                         UserRepository userRepository,
                         EnrollmentRepository enrollmentRepository,
                         ActivityLogService activityLogService) {
        this.lessonRepository = lessonRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.activityLogService = activityLogService;
    }

    @Transactional
    public Lesson createLesson(Long courseId, String title, String content, MultipartFile file, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.INSTRUCTOR) {
            throw new RuntimeException("Only instructors can create lessons");
        }

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        if (!course.getCreatedByEmail().equals(userEmail)) {
            throw new RuntimeException("You can only add lessons to your own courses");
        }

        String safeTitle = title == null ? "" : title.trim();
        if (safeTitle.isBlank()) {
            throw new RuntimeException("Lesson title is required");
        }

        Lesson lesson = new Lesson(safeTitle, content, course);

        if (file != null && !file.isEmpty()) {
            saveLessonFile(lesson, file);
        }

        Lesson saved = lessonRepository.save(lesson);

        activityLogService.log(
                userEmail,
                "LESSON_CREATE",
                "Created lesson: " + saved.getTitle(),
                course.getTitle()
        );

        return saved;
    }

    public List<Lesson> getLessonsByCourse(Long courseId) {
        return lessonRepository.findByCourseId(courseId);
    }

    @Transactional
    public Lesson updateLesson(Long lessonId,
                               String title,
                               String content,
                               MultipartFile file,
                               boolean removeFile,
                               String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.INSTRUCTOR) {
            throw new RuntimeException("Only instructors can update lessons");
        }

        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found"));

        Course course = lesson.getCourse();

        if (!course.getCreatedByEmail().equals(userEmail)) {
            throw new RuntimeException("You can only update lessons in your own courses");
        }

        String safeTitle = title == null ? "" : title.trim();
        if (safeTitle.isBlank()) {
            throw new RuntimeException("Lesson title is required");
        }

        lesson.setTitle(safeTitle);
        lesson.setContent(content);

        if (removeFile) {
            deleteLessonFileIfExists(lesson);
            lesson.setOriginalFileName(null);
            lesson.setStoredFileName(null);
        }

        if (file != null && !file.isEmpty()) {
            deleteLessonFileIfExists(lesson);
            lesson.setOriginalFileName(null);
            lesson.setStoredFileName(null);
            saveLessonFile(lesson, file);
        }

        Lesson saved = lessonRepository.save(lesson);

        activityLogService.log(
                userEmail,
                "LESSON_EDIT",
                "Edited lesson: " + saved.getTitle(),
                course.getTitle()
        );

        return saved;
    }

    @Transactional
    public void deleteLesson(Long lessonId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.INSTRUCTOR) {
            throw new RuntimeException("Only instructors can delete lessons");
        }

        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found"));

        Course course = lesson.getCourse();

        if (!course.getCreatedByEmail().equals(userEmail)) {
            throw new RuntimeException("You can only delete lessons in your own courses");
        }

        String title = lesson.getTitle();
        String courseTitle = course.getTitle();

        deleteLessonFileIfExists(lesson);
        lessonRepository.delete(lesson);

        activityLogService.log(
                userEmail,
                "LESSON_DELETE",
                "Deleted lesson: " + title,
                courseTitle
        );
    }

    public Resource downloadLessonFile(Long lessonId, String userEmail) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found"));

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Course course = lesson.getCourse();

        boolean allowed = false;

        if (user.getRole() == Role.INSTRUCTOR && course.getCreatedByEmail().equals(userEmail)) {
            allowed = true;
        }

        if (user.getRole() == Role.STUDENT &&
                enrollmentRepository.existsByStudentEmailAndCourse(userEmail, course)) {
            allowed = true;
        }

        if (user.getRole() == Role.ADMIN) {
            allowed = true;
        }

        if (!allowed) {
            throw new RuntimeException("You are not allowed to download this lesson file");
        }

        if (lesson.getStoredFileName() == null || lesson.getStoredFileName().isBlank()) {
            throw new RuntimeException("This lesson has no file");
        }

        try {
            Path filePath = Paths.get("uploads", "lessons", lesson.getStoredFileName());
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new RuntimeException("Lesson file not found");
            }

            return resource;
        } catch (Exception e) {
            throw new RuntimeException("Could not load lesson file");
        }
    }

    public Lesson getLessonById(Long lessonId) {
        return lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found"));
    }

    public void deleteLessonFileIfExists(Lesson lesson) {
        if (lesson.getStoredFileName() == null || lesson.getStoredFileName().isBlank()) {
            return;
        }

        try {
            Path filePath = Paths.get("uploads", "lessons", lesson.getStoredFileName());
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            // ignore
        }
    }

    private void saveLessonFile(Lesson lesson, MultipartFile file) {
        try {
            Path uploadDir = Paths.get("uploads", "lessons");
            Files.createDirectories(uploadDir);

            String originalFileName = file.getOriginalFilename();
            String safeOriginalName = originalFileName == null ? "file" : originalFileName.replaceAll("[^a-zA-Z0-9._-]", "_");
            String storedFileName = UUID.randomUUID() + "_" + safeOriginalName;

            Path targetPath = uploadDir.resolve(storedFileName);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            lesson.setOriginalFileName(originalFileName);
            lesson.setStoredFileName(storedFileName);
        } catch (IOException e) {
            throw new RuntimeException("Could not save lesson file");
        }
    }
}
