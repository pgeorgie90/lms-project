package gr.lms.lms;

import gr.lms.lms.dto.CreateAnnouncementRequest;
import gr.lms.lms.dto.UpdateAnnouncementRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

    private final AnnouncementService announcementService;

    public AnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @GetMapping("/course/{courseId}")
    public List<Announcement> getAnnouncementsByCourse(@PathVariable Long courseId,
                                                       Authentication auth) {
        String email = auth.getName();
        return announcementService.getAnnouncementsByCourse(courseId, email);
    }

    @PostMapping("/course/{courseId}")
    public Announcement createAnnouncement(@PathVariable Long courseId,
                                           @Valid @RequestBody CreateAnnouncementRequest req,
                                           Authentication auth) {
        String email = auth.getName();
        return announcementService.createAnnouncement(courseId, req, email);
    }

    @PutMapping("/{announcementId}")
    public Announcement updateAnnouncement(@PathVariable Long announcementId,
                                           @Valid @RequestBody UpdateAnnouncementRequest req,
                                           Authentication auth) {
        String email = auth.getName();
        return announcementService.updateAnnouncement(announcementId, req, email);
    }

    @DeleteMapping("/{announcementId}")
    public void deleteAnnouncement(@PathVariable Long announcementId,
                                   Authentication auth) {
        String email = auth.getName();
        announcementService.deleteAnnouncement(announcementId, email);
    }
}
