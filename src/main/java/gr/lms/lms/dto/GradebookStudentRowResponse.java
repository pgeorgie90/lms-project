package gr.lms.lms.dto;

import java.util.LinkedHashMap;
import java.util.Map;

public class GradebookStudentRowResponse {

    public String studentEmail;
    public String studentFullName;
    public Map<String, String> assignmentGrades = new LinkedHashMap<>();
    public Map<String, String> quizScores = new LinkedHashMap<>();
    public Double averageAssignments;
    public Double averageQuizzes;

    public GradebookStudentRowResponse() {
    }

    public GradebookStudentRowResponse(String studentEmail, String studentFullName) {
        this.studentEmail = studentEmail;
        this.studentFullName = studentFullName;
    }
}
