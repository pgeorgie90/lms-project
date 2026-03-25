package gr.lms.lms.dto;

import gr.lms.lms.Role;
import jakarta.validation.constraints.NotNull;

public class UpdateUserRoleRequest {

    @NotNull
    public Role role;
}
