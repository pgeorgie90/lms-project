package gr.lms.lms.dto;

import jakarta.validation.constraints.NotBlank;

public class UpdateLessonRequest {

    @NotBlank
    public String title;

    public String content;
}
