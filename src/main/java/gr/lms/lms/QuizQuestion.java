package gr.lms.lms;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "quiz_questions")
public class QuizQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 3000)
    private String questionText;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "quiz_id")
    private Quiz quiz;

    public QuizQuestion() {
    }

    public QuizQuestion(String questionText, Quiz quiz) {
        this.questionText = questionText;
        this.quiz = quiz;
    }

    public Long getId() {
        return id;
    }

    public String getQuestionText() {
        return questionText;
    }

    public Quiz getQuiz() {
        return quiz;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public void setQuiz(Quiz quiz) {
        this.quiz = quiz;
    }
}
