package gr.lms.lms;

import gr.lms.lms.dto.DashboardStatsResponse;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/api/dashboard/stats")
    public DashboardStatsResponse getStats(Authentication auth) {
        String email = auth.getName();
        return dashboardService.getDashboardStats(email);
    }
}
