package gr.lms.lms.dto;

import java.util.ArrayList;
import java.util.List;

public class CourseGradebookResponse {

    public Long courseId;
    public String courseTitle;
    public List<String> assignmentTitles = new ArrayList<>();
    public List<String> quizTitles = new ArrayList<>();
    public List<GradebookStudentRowResponse> students = new ArrayList<>();

    public CourseGradebookResponse() {
    }
}
