package gr.lms.lms.dto;

import java.util.LinkedHashMap;
import java.util.Map;

public class StudentCourseGradeResponse {

    public Long courseId;
    public String courseTitle;
    public Map<String, String> assignmentGrades = new LinkedHashMap<>();
    public Map<String, String> quizScores = new LinkedHashMap<>();
    public Double averageAssignments;
    public Double averageQuizzes;

    public StudentCourseGradeResponse() {
    }
}
