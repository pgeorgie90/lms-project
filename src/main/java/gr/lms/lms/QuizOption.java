package gr.lms.lms;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "quiz_options")
public class QuizOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 2000)
    private String optionText;

    @Column(nullable = false)
    private boolean correctOption;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "question_id")
    private QuizQuestion question;

    public QuizOption() {
    }

    public QuizOption(String optionText, boolean correctOption, QuizQuestion question) {
        this.optionText = optionText;
        this.correctOption = correctOption;
        this.question = question;
    }

    public Long getId() {
        return id;
    }

    public String getOptionText() {
        return optionText;
    }

    public boolean isCorrectOption() {
        return correctOption;
    }

    public QuizQuestion getQuestion() {
        return question;
    }

    public void setOptionText(String optionText) {
        this.optionText = optionText;
    }

    public void setCorrectOption(boolean correctOption) {
        this.correctOption = correctOption;
    }

    public void setQuestion(QuizQuestion question) {
        this.question = question;
    }
}
