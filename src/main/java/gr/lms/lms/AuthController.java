package gr.lms.lms;

import gr.lms.lms.dto.RegisterRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;

    public AuthController(AuthService authService, UserRepository userRepository){
        this.authService = authService;
        this.userRepository = userRepository;
    }

    @PostMapping("/register")
    public User register(@Valid @RequestBody RegisterRequest req){
        return authService.register(req);
    }

    @GetMapping("/me")
    public MeResponse me(Authentication auth){
        if(auth == null) return null;
        User u = userRepository.findByEmail(auth.getName()).orElseThrow();
        return new MeResponse(u.getId(), u.getFullName(), u.getEmail(), u.getRole());
    }

    public record MeResponse(Long id, String fullName, String email, Role role){}
}