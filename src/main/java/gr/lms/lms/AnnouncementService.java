package gr.lms.lms;

import gr.lms.lms.dto.CreateAnnouncementRequest;
import gr.lms.lms.dto.UpdateAnnouncementRequest;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ActivityLogService activityLogService;

    public AnnouncementService(AnnouncementRepository announcementRepository,
                               CourseRepository courseRepository,
                               UserRepository userRepository,
                               EnrollmentRepository enrollmentRepository,
                               ActivityLogService activityLogService) {
        this.announcementRepository = announcementRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.activityLogService = activityLogService;
    }

    public Announcement createAnnouncement(Long courseId, CreateAnnouncementRequest req, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.INSTRUCTOR) {
            throw new RuntimeException("Only instructors can create announcements");
        }

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        if (!course.getCreatedByEmail().equals(userEmail)) {
            throw new RuntimeException("You can only create announcements in your own courses");
        }

        Announcement announcement = new Announcement(
                req.title,
                req.content,
                LocalDateTime.now(),
                userEmail,
                course
        );

        Announcement saved = announcementRepository.save(announcement);

        activityLogService.log(
                userEmail,
                "ANNOUNCEMENT_CREATE",
                "Created announcement: " + saved.getTitle(),
                course.getTitle()
        );

        return saved;
    }

    public List<Announcement> getAnnouncementsByCourse(Long courseId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        if (user.getRole() == Role.INSTRUCTOR) {
            if (!course.getCreatedByEmail().equals(userEmail)) {
                throw new RuntimeException("You can only view announcements of your own courses");
            }
        }

        if (user.getRole() == Role.STUDENT) {
            boolean enrolled = enrollmentRepository.existsByStudentEmailAndCourse(userEmail, course);
            if (!enrolled) {
                throw new RuntimeException("You must enroll in the course to view announcements");
            }
        }

        return announcementRepository.findByCourseIdOrderByCreatedAtDesc(courseId);
    }

    public Announcement updateAnnouncement(Long announcementId, UpdateAnnouncementRequest req, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.INSTRUCTOR) {
            throw new RuntimeException("Only instructors can update announcements");
        }

        Announcement announcement = announcementRepository.findById(announcementId)
                .orElseThrow(() -> new RuntimeException("Announcement not found"));

        if (!announcement.getCourse().getCreatedByEmail().equals(userEmail)) {
            throw new RuntimeException("You can only update announcements in your own courses");
        }

        announcement.setTitle(req.title);
        announcement.setContent(req.content);

        Announcement saved = announcementRepository.save(announcement);

        activityLogService.log(
                userEmail,
                "ANNOUNCEMENT_EDIT",
                "Edited announcement: " + saved.getTitle(),
                saved.getCourse().getTitle()
        );

        return saved;
    }

    public void deleteAnnouncement(Long announcementId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.INSTRUCTOR) {
            throw new RuntimeException("Only instructors can delete announcements");
        }

        Announcement announcement = announcementRepository.findById(announcementId)
                .orElseThrow(() -> new RuntimeException("Announcement not found"));

        if (!announcement.getCourse().getCreatedByEmail().equals(userEmail)) {
            throw new RuntimeException("You can only delete announcements in your own courses");
        }

        String title = announcement.getTitle();
        String courseTitle = announcement.getCourse().getTitle();

        announcementRepository.delete(announcement);

        activityLogService.log(
                userEmail,
                "ANNOUNCEMENT_DELETE",
                "Deleted announcement: " + title,
                courseTitle
        );
    }
}
