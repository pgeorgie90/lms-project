package gr.lms.lms.dto;

import jakarta.validation.constraints.NotBlank;

public class UpdateAnnouncementRequest {

    @NotBlank
    public String title;

    @NotBlank
    public String content;
}
