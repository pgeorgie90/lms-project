package gr.lms.lms.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateCourseRequest {

    @NotBlank
    public String title;

    public String description;
}