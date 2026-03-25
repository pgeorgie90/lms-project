package gr.lms.lms;

import gr.lms.lms.dto.UpdateUserRoleRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/users")
    public List<User> getAllUsers(Authentication auth) {
        String email = auth.getName();
        return adminService.getAllUsers(email);
    }

    @PutMapping("/users/{userId}/role")
    public User updateUserRole(@PathVariable Long userId,
                               @Valid @RequestBody UpdateUserRoleRequest req,
                               Authentication auth) {
        String email = auth.getName();
        return adminService.updateUserRole(userId, req, email);
    }

    @DeleteMapping("/users/{userId}")
    public String deleteUser(@PathVariable Long userId, Authentication auth) {
        String email = auth.getName();
        adminService.deleteUser(userId, email);
        return "User deleted successfully";
    }

    @GetMapping("/courses")
    public List<Course> getAllCourses(Authentication auth) {
        String email = auth.getName();
        return adminService.getAllCourses(email);
    }
}
