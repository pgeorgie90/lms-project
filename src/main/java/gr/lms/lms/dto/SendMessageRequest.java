package gr.lms.lms.dto;

import java.util.ArrayList;
import java.util.List;

public class SendMessageRequest {

    public List<String> recipientEmails = new ArrayList<>();
    public String subject;
    public String body;
}
