package gr.lms.lms.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class GradeSubmissionRequest {

    @NotNull
    @Min(0)
    @Max(100)
    public Integer grade;

    public String feedback;
}
