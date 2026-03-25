package gr.lms.lms;

import gr.lms.lms.dto.UpcomingDeadlineResponse;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/deadlines")
public class DeadlinesController {

    private final DeadlinesService deadlinesService;

    public DeadlinesController(DeadlinesService deadlinesService) {
        this.deadlinesService = deadlinesService;
    }

    @GetMapping("/me")
    public List<UpcomingDeadlineResponse> getMyDeadlines(Authentication auth) {
        String email = auth.getName();
        return deadlinesService.getMyDeadlines(email);
    }
}
