package gr.lms.lms.dto;

public class DashboardStatsResponse {

    public String role;
    public int totalCourses;
    public int totalLessons;
    public int totalAssignments;
    public int totalQuizzes;

    public DashboardStatsResponse() {
    }

    public DashboardStatsResponse(String role, int totalCourses, int totalLessons, int totalAssignments, int totalQuizzes) {
        this.role = role;
        this.totalCourses = totalCourses;
        this.totalLessons = totalLessons;
        this.totalAssignments = totalAssignments;
        this.totalQuizzes = totalQuizzes;
    }
}
