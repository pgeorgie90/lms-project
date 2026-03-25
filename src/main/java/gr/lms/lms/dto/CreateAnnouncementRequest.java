package gr.lms.lms.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateAnnouncementRequest {

    @NotBlank
    public String title;

    @NotBlank
    public String content;
}
