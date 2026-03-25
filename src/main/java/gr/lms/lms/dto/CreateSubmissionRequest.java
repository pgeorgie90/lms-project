package gr.lms.lms.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateSubmissionRequest {

    @NotBlank
    public String submissionText;
}