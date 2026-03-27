package gr.lms.lms;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;
import gr.lms.lms.dto.CourseGradebookResponse;
import gr.lms.lms.dto.GradebookStudentRowResponse;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Service;

@Service
public class GradebookPdfService {

    private final GradebookService gradebookService;

    public GradebookPdfService(GradebookService gradebookService) {
        this.gradebookService = gradebookService;
    }

    public byte[] generateCourseGradebookPdf(Long courseId, String userEmail) {
        CourseGradebookResponse data = gradebookService.getCourseGradebook(courseId, userEmail);

        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdfDocument = new PdfDocument(writer);
            Document document = new Document(pdfDocument);

            document.add(new Paragraph("LMS Gradebook Report")
                    .setBold()
                    .setFontSize(18));

            document.add(new Paragraph("Course: " + data.courseTitle)
                    .setFontSize(14));

            document.add(new Paragraph("Exported at: " +
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
                    .setFontSize(10));

            document.add(new Paragraph(" "));

            int totalColumns = 4 + data.assignmentTitles.size() + data.quizTitles.size();
            float[] columnWidths = new float[totalColumns];
            columnWidths[0] = 4f;
            columnWidths[1] = 4f;

            int index = 2;
            for (int i = 0; i < data.assignmentTitles.size(); i++) {
                columnWidths[index++] = 3f;
            }
            for (int i = 0; i < data.quizTitles.size(); i++) {
                columnWidths[index++] = 3f;
            }

            columnWidths[index++] = 3f;
            columnWidths[index] = 3f;

            Table table = new Table(UnitValue.createPercentArray(columnWidths))
                    .useAllAvailableWidth();

            addHeaderCell(table, "Student Name");
            addHeaderCell(table, "Student Email");

            for (String assignmentTitle : data.assignmentTitles) {
                addHeaderCell(table, "Assignment: " + assignmentTitle);
            }

            for (String quizTitle : data.quizTitles) {
                addHeaderCell(table, "Quiz: " + quizTitle);
            }

            addHeaderCell(table, "Average Assignments");
            addHeaderCell(table, "Average Quizzes");

            for (GradebookStudentRowResponse row : data.students) {
                table.addCell(new Cell().add(new Paragraph(valueOrDash(row.studentFullName))));
                table.addCell(new Cell().add(new Paragraph(valueOrDash(row.studentEmail))));

                for (String assignmentTitle : data.assignmentTitles) {
                    String value = row.assignmentGrades.get(assignmentTitle);
                    table.addCell(new Cell().add(new Paragraph(valueOrDash(value))));
                }

                for (String quizTitle : data.quizTitles) {
                    String value = row.quizScores.get(quizTitle);
                    table.addCell(new Cell().add(new Paragraph(valueOrDash(value))));
                }

                table.addCell(new Cell().add(new Paragraph(
                        row.averageAssignments == null ? "-" : row.averageAssignments + "/100"
                )));

                table.addCell(new Cell().add(new Paragraph(
                        row.averageQuizzes == null ? "-" : row.averageQuizzes + "/100"
                )));
            }

            document.add(table);
            document.close();

            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Could not generate gradebook PDF");
        }
    }

    private void addHeaderCell(Table table, String text) {
        table.addHeaderCell(
                new Cell()
                        .add(new Paragraph(text).setBold())
                        .setBackgroundColor(ColorConstants.LIGHT_GRAY)
        );
    }

    private String valueOrDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }
}
