package com.example.quizapp.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Subject {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 100)
    private String name;

    @Column(length = 300)
    private String description;

    /** Time allowed for one attempt. */
    private int timeLimitMinutes = 10;

    /** Minimum percentage needed to pass. */
    private int passPercentage = 40;

    @OneToMany(mappedBy = "subject", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<Question> questions = new ArrayList<>();

    protected Subject() {}

    public Subject(String name, String description, int timeLimitMinutes, int passPercentage) {
        update(name, description, timeLimitMinutes, passPercentage);
    }

    public void update(String name, String description, int timeLimitMinutes, int passPercentage) {
        this.name = name;
        this.description = description;
        this.timeLimitMinutes = timeLimitMinutes;
        this.passPercentage = passPercentage;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getTimeLimitMinutes() { return timeLimitMinutes; }
    public int getPassPercentage() { return passPercentage; }
    public List<Question> getQuestions() { return questions; }
    public int getQuestionCount() { return questions.size(); }
}
