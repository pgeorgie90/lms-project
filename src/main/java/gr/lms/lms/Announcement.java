package gr.lms.lms;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "announcements")
public class Announcement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 10000, nullable = false)
    private String content;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private String createdByEmail;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "course_id")
    private Course course;

    public Announcement() {
    }

    public Announcement(String title, String content, LocalDateTime createdAt, String createdByEmail, Course course) {
        this.title = title;
        this.content = content;
        this.createdAt = createdAt;
        this.createdByEmail = createdByEmail;
        this.course = course;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getCreatedByEmail() {
        return createdByEmail;
    }

    public Course getCourse() {
        return course;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setCreatedByEmail(String createdByEmail) {
        this.createdByEmail = createdByEmail;
    }

    public void setCourse(Course course) {
        this.course = course;
    }
}
