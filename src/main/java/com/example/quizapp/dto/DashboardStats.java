package com.example.quizapp.dto;

import com.example.quizapp.model.Result;
import java.util.List;

public class DashboardStats {
    private final long students;
    private final long subjects;
    private final long questions;
    private final long attempts;
    private final int averagePercentage;
    private final int passRate;
    private final List<SubjectStats> subjectStats;
    private final List<Result> recentResults;

    public DashboardStats(long students, long subjects, long questions, long attempts, int averagePercentage,
                          int passRate, List<SubjectStats> subjectStats, List<Result> recentResults) {
        this.students = students; this.subjects = subjects; this.questions = questions;
        this.attempts = attempts; this.averagePercentage = averagePercentage; this.passRate = passRate;
        this.subjectStats = subjectStats; this.recentResults = recentResults;
    }

    public long getStudents() { return students; }
    public long getSubjects() { return subjects; }
    public long getQuestions() { return questions; }
    public long getAttempts() { return attempts; }
    public int getAveragePercentage() { return averagePercentage; }
    public int getPassRate() { return passRate; }
    public List<SubjectStats> getSubjectStats() { return subjectStats; }
    public List<Result> getRecentResults() { return recentResults; }
}
