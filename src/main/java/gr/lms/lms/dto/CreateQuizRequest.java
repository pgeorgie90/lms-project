package gr.lms.lms.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateQuizRequest {

    @NotBlank
    public String title;
}
