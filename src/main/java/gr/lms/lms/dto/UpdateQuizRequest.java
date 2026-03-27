package gr.lms.lms.dto;

import jakarta.validation.constraints.NotBlank;

public class UpdateQuizRequest {

    @NotBlank
    public String title;
}
