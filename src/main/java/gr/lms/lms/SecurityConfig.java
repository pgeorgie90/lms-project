package gr.lms.lms;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(UserRepository userRepository) {
        return username -> {
            User u = userRepository.findByEmail(username.toLowerCase().trim())
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));

            return org.springframework.security.core.userdetails.User
                    .withUsername(u.getEmail())
                    .password(u.getPasswordHash())
                    .roles(u.getRole().name())
                    .build();
        };
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .headers(h -> h.frameOptions(f -> f.disable()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/", "/index.html",
                                "/login.html", "/register.html",
                                "/css/**", "/js/**",
                                "/api/ping",
                                "/api/auth/register",
                                "/h2-console/**"
                        ).permitAll()
                        .requestMatchers(
                                "/dashboard.html",
                                "/profile.html",
                                "/activity.html",
                                "/courses.html",
                                "/my-courses.html",
                                "/course-details.html",
                                "/quiz-details.html",
                                "/admin.html",
                                "/admin-reports.html",
                                "/gradebook.html",
                                "/deadlines.html",
                                "/help.html",
                                "/messages.html",
                                "/api/auth/me",
                                "/api/auth/logout",
                                "/api/profile/**",
                                "/api/activity/**",
                                "/api/dashboard/**",
                                "/api/courses/**",
                                "/api/enrollments/**",
                                "/api/lessons/**",
                                "/api/assignments/**",
                                "/api/quizzes/**",
                                "/api/admin/**",
                                "/api/announcements/**",
                                "/api/gradebook/**",
                                "/api/deadlines/**",
                                "/api/messages/**"
                        ).authenticated()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login.html")
                        .loginProcessingUrl("/api/auth/login")
                        .defaultSuccessUrl("/dashboard.html", true)
                        .failureUrl("/login.html?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .logoutSuccessUrl("/login.html?logout=true")
                )
                .build();
    }
}
