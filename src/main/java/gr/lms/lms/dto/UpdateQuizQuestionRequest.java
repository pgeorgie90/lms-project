package gr.lms.lms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class UpdateQuizQuestionRequest {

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

    @NotNull
    public Integer correctOptionIndex;
}
