package gr.lms.lms.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateQuizQuestionRequest {

    @NotBlank
    public String questionText;

    @NotBlank
    public String option1;

    @NotBlank
    public String option2;

    @NotBlank
    public String option3;

    @NotBlank
    public String option4;

    public Integer correctOptionIndex;
}
