package com.example.quizapp.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "results")
public class Result {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String studentName;

    /** Kept as plain values so results survive even if the subject is deleted later. */
    private Long subjectId;
    private String subjectName;

    private int score;
    private int total;
    private int percentage;
    private boolean passed;
    private int timeTakenSeconds;
    private LocalDateTime takenAt = LocalDateTime.now();

    @OneToMany(mappedBy = "result", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<ResultAnswer> answers = new ArrayList<>();

    protected Result() {}

    public Result(String studentName, Subject subject) {
        this.studentName = studentName;
        this.subjectId = subject.getId();
        this.subjectName = subject.getName();
    }

    public void addAnswer(ResultAnswer answer) {
        answer.setResult(this);
        answers.add(answer);
    }

    public void finish(int score, int total, int passPercentage, int timeTakenSeconds) {
        this.score = score;
        this.total = total;
        this.percentage = total == 0 ? 0 : (int) Math.round(score * 100.0 / total);
        this.passed = this.percentage >= passPercentage;
        this.timeTakenSeconds = timeTakenSeconds;
    }

    public String getTimeTakenDisplay() {
        return (timeTakenSeconds / 60) + "m " + (timeTakenSeconds % 60) + "s";
    }

    public Long getId() { return id; }
    public String getStudentName() { return studentName; }
    public Long getSubjectId() { return subjectId; }
    public String getSubjectName() { return subjectName; }
    public int getScore() { return score; }
    public int getTotal() { return total; }
    public int getPercentage() { return percentage; }
    public boolean isPassed() { return passed; }
    public int getTimeTakenSeconds() { return timeTakenSeconds; }
    public LocalDateTime getTakenAt() { return takenAt; }
    public List<ResultAnswer> getAnswers() { return answers; }
}
