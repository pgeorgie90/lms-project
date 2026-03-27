package gr.lms.lms;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String senderEmail;
    private String recipientEmail;
    private String subject;

    @Column(length = 5000)
    private String body;

    private boolean readFlag;
    private boolean supportRequest;
    private LocalDateTime createdAt;

    public Message() {
    }

    public Message(String senderEmail,
                   String recipientEmail,
                   String subject,
                   String body,
                   boolean readFlag,
                   boolean supportRequest,
                   LocalDateTime createdAt) {
        this.senderEmail = senderEmail;
        this.recipientEmail = recipientEmail;
        this.subject = subject;
        this.body = body;
        this.readFlag = readFlag;
        this.supportRequest = supportRequest;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getSenderEmail() {
        return senderEmail;
    }

    public void setSenderEmail(String senderEmail) {
        this.senderEmail = senderEmail;
    }

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public void setRecipientEmail(String recipientEmail) {
        this.recipientEmail = recipientEmail;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public boolean isReadFlag() {
        return readFlag;
    }

    public void setReadFlag(boolean readFlag) {
        this.readFlag = readFlag;
    }

    public boolean isSupportRequest() {
        return supportRequest;
    }

    public void setSupportRequest(boolean supportRequest) {
        this.supportRequest = supportRequest;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
