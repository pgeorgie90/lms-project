package gr.lms.lms.dto;

import gr.lms.lms.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class RegisterRequest {
    @NotBlank
    public String fullName;

    @Email
    @NotBlank
    public String email;

    @NotBlank
    public String password;

    @NotNull
    public Role role;
}