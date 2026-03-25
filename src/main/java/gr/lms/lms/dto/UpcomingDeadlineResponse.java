package gr.lms.lms.dto;

public class UpcomingDeadlineResponse {

    public Long courseId;
    public String courseTitle;
    public Long assignmentId;
    public String assignmentTitle;
    public String dueDate;
    public String status;
    public long daysLeft;

    public UpcomingDeadlineResponse() {
    }
}