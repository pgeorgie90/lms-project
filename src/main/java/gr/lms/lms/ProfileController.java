package gr.lms.lms;

import gr.lms.lms.dto.ChangePasswordRequest;
import gr.lms.lms.dto.UpdateProfileRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public User getProfile(Authentication auth) {
        String email = auth.getName();
        return profileService.getProfile(email);
    }

    @PutMapping
    public User updateProfile(@Valid @RequestBody UpdateProfileRequest req,
                              Authentication auth) {
        String email = auth.getName();
        return profileService.updateProfile(email, req);
    }

    @PutMapping("/change-password")
    public String changePassword(@Valid @RequestBody ChangePasswordRequest req,
                                 Authentication auth) {
        String email = auth.getName();
        profileService.changePassword(email, req);
        return "Password changed successfully";
    }
}
