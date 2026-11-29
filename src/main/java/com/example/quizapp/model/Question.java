package com.example.quizapp.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
public class Question {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_id")
    private Subject subject;

    @Column(length = 1000, nullable = false)
    private String questionText;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;

    /** 0 = A, 1 = B, 2 = C, 3 = D */
    private int correct;

    /** Shown to the student after the quiz (why this answer is right). */
    @Column(length = 1000)
    private String explanation;

    protected Question() {}

    public Question(Subject subject) { this.subject = subject; }

    public void update(String text, String a, String b, String c, String d, int correct, String explanation) {
        this.questionText = text;
        this.optionA = a; this.optionB = b; this.optionC = c; this.optionD = d;
        this.correct = correct;
        this.explanation = explanation;
    }

    public List<String> getOptions() { return List.of(optionA, optionB, optionC, optionD); }
    public String correctLetter() { return String.valueOf((char) ('A' + correct)); }

    public Long getId() { return id; }
    public Subject getSubject() { return subject; }
    public String getQuestionText() { return questionText; }
    public String getOptionA() { return optionA; }
    public String getOptionB() { return optionB; }
    public String getOptionC() { return optionC; }
    public String getOptionD() { return optionD; }
    public int getCorrect() { return correct; }
    public String getExplanation() { return explanation; }
}
