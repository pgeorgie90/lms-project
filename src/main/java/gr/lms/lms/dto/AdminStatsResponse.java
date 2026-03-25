package gr.lms.lms.dto;

import java.util.ArrayList;
import java.util.List;

public class AdminStatsResponse {

    public long totalUsers;
    public long totalStudents;
    public long totalInstructors;
    public long totalAdmins;

    public long totalCourses;
    public long totalLessons;
    public long totalAssignments;
    public long totalQuizzes;
    public long totalEnrollments;
    public long totalSubmissions;

    public Double averageSubmissionGrade;
    public Double averageQuizPercent;

    public List<SimpleStatRow> topInstructorsByCourses = new ArrayList<>();
    public List<SimpleStatRow> topCoursesByEnrollments = new ArrayList<>();

    public static class SimpleStatRow {
        public String label;
        public long value;

        public SimpleStatRow() {
        }

        public SimpleStatRow(String label, long value) {
            this.label = label;
            this.value = value;
        }
    }
}
