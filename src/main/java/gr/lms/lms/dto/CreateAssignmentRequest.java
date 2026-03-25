package gr.lms.lms.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateAssignmentRequest {

    @NotBlank
    public String title;

    public String description;

    @NotBlank
    public String dueDate;
}