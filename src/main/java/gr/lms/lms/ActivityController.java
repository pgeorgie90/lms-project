package gr.lms.lms;

import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/activity")
public class ActivityController {

    private final ActivityLogService activityLogService;
    private final UserRepository userRepository;

    public ActivityController(ActivityLogService activityLogService,
                              UserRepository userRepository) {
        this.activityLogService = activityLogService;
        this.userRepository = userRepository;
    }

    @GetMapping("/me")
    public List<ActivityLog> getMyActivity(Authentication auth) {
        String email = auth.getName();
        return activityLogService.getMyActivity(email);
    }

    @GetMapping("/all")
    public List<ActivityLog> getAllActivity(Authentication auth) {
        String email = auth.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.ADMIN) {
            throw new RuntimeException("Only admins can view all activity");
        }

        return activityLogService.getAllActivity();
    }
}
