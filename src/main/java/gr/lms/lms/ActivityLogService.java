package gr.lms.lms;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ActivityLogService {

    private final ActivityLogRepository activityLogRepository;
    private final UserRepository userRepository;

    public ActivityLogService(ActivityLogRepository activityLogRepository,
                              UserRepository userRepository) {
        this.activityLogRepository = activityLogRepository;
        this.userRepository = userRepository;
    }

    public void log(String actorEmail, String activityType, String message, String courseTitle) {
        User user = userRepository.findByEmail(actorEmail)
                .orElse(null);

        String actorRole = user != null ? user.getRole().name() : "UNKNOWN";

        ActivityLog log = new ActivityLog(
                actorEmail,
                actorRole,
                activityType,
                message,
                courseTitle,
                LocalDateTime.now()
        );

        activityLogRepository.save(log);
    }

    public List<ActivityLog> getMyActivity(String email) {
        return activityLogRepository.findTop100ByActorEmailOrderByCreatedAtDesc(email);
    }

    public List<ActivityLog> getAllActivity() {
        return activityLogRepository.findTop100ByOrderByCreatedAtDesc();
    }
}
