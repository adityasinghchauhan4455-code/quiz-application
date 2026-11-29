package com.example.quizapp.model;

import jakarta.persistence.*;
import java.util.List;

/** Snapshot of one question + the student's answer, so the review stays correct even if the teacher edits the question later. */
@Entity
@Table(name = "result_answers")
public class ResultAnswer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "result_id")
    private Result result;

    @Column(length = 1000)
    private String questionText;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private int correctOption;
    /** -1 means the student left it unanswered. */
    private int selectedOption;
    @Column(length = 1000)
    private String explanation;

    protected ResultAnswer() {}

    public ResultAnswer(Question q, int selectedOption) {
        this.questionText = q.getQuestionText();
        this.optionA = q.getOptionA(); this.optionB = q.getOptionB();
        this.optionC = q.getOptionC(); this.optionD = q.getOptionD();
        this.correctOption = q.getCorrect();
        this.explanation = q.getExplanation();
        this.selectedOption = selectedOption;
    }

    public List<String> getOptions() { return List.of(optionA, optionB, optionC, optionD); }
    public boolean isAnswered() { return selectedOption >= 0; }
    public boolean isCorrect() { return selectedOption == correctOption; }

    void setResult(Result result) { this.result = result; }
    public Long getId() { return id; }
    public String getQuestionText() { return questionText; }
    public int getCorrectOption() { return correctOption; }
    public int getSelectedOption() { return selectedOption; }
    public String getExplanation() { return explanation; }
}
