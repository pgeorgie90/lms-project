package gr.lms.lms;

import gr.lms.lms.dto.ChangePasswordRequest;
import gr.lms.lms.dto.UpdateProfileRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class ProfileService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ActivityLogService activityLogService;

    public ProfileService(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          ActivityLogService activityLogService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.activityLogService = activityLogService;
    }

    public User getProfile(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public User updateProfile(String email, UpdateProfileRequest req) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setFullName(req.fullName);
        User saved = userRepository.save(user);

        activityLogService.log(
                email,
                "PROFILE_UPDATE",
                "Updated profile full name",
                null
        );

        return saved;
    }

    public void changePassword(String email, ChangePasswordRequest req) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(req.currentPassword, user.getPasswordHash())) {
            throw new RuntimeException("Current password is incorrect");
        }

        if (req.newPassword == null || req.newPassword.trim().length() < 4) {
            throw new RuntimeException("New password must be at least 4 characters");
        }

        user.setPasswordHash(passwordEncoder.encode(req.newPassword));
        userRepository.save(user);

        activityLogService.log(
                email,
                "PASSWORD_CHANGE",
                "Changed account password",
                null
        );
    }
}
