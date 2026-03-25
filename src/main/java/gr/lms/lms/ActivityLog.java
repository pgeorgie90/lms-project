package gr.lms.lms;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "activity_logs")
public class ActivityLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String actorEmail;

    @Column(nullable = false)
    private String actorRole;

    @Column(nullable = false)
    private String activityType;

    @Column(nullable = false, length = 1000)
    private String message;

    private String courseTitle;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public ActivityLog() {
    }

    public ActivityLog(String actorEmail,
                       String actorRole,
                       String activityType,
                       String message,
                       String courseTitle,
                       LocalDateTime createdAt) {
        this.actorEmail = actorEmail;
        this.actorRole = actorRole;
        this.activityType = activityType;
        this.message = message;
        this.courseTitle = courseTitle;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getActorEmail() {
        return actorEmail;
    }

    public String getActorRole() {
        return actorRole;
    }

    public String getActivityType() {
        return activityType;
    }

    public String getMessage() {
        return message;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setActorEmail(String actorEmail) {
        this.actorEmail = actorEmail;
    }

    public void setActorRole(String actorRole) {
        this.actorRole = actorRole;
    }

    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setCourseTitle(String courseTitle) {
        this.courseTitle = courseTitle;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
