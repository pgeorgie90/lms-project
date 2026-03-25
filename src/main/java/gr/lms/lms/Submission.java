package gr.lms.lms;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "submissions",
    uniqueConstraints = @UniqueConstraint(columnNames = {"studentEmail", "assignment_id"})
)
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String studentEmail;

    @Column(length = 10000)
    private String submissionText;

    @Column(nullable = false)
    private LocalDateTime submittedAt;

    private Integer grade;

    @Column(length = 5000)
    private String feedback;

    private String originalFileName;

    private String storedFileName;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "assignment_id")
    private Assignment assignment;

    public Submission() {
    }

    public Submission(String studentEmail, String submissionText, LocalDateTime submittedAt, Assignment assignment) {
        this.studentEmail = studentEmail;
        this.submissionText = submissionText;
        this.submittedAt = submittedAt;
        this.assignment = assignment;
    }

    public Long getId() {
        return id;
    }

    public String getStudentEmail() {
        return studentEmail;
    }

    public String getSubmissionText() {
        return submissionText;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public Integer getGrade() {
        return grade;
    }

    public String getFeedback() {
        return feedback;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public String getStoredFileName() {
        return storedFileName;
    }

    public Assignment getAssignment() {
        return assignment;
    }

    public void setStudentEmail(String studentEmail) {
        this.studentEmail = studentEmail;
    }

    public void setSubmissionText(String submissionText) {
        this.submissionText = submissionText;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public void setGrade(Integer grade) {
        this.grade = grade;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }

    public void setStoredFileName(String storedFileName) {
        this.storedFileName = storedFileName;
    }

    public void setAssignment(Assignment assignment) {
        this.assignment = assignment;
    }
}
