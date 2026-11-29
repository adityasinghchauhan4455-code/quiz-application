package com.example.quizapp.dto;

public class SubjectStats {
    private final String subjectName;
    private final long attempts;
    private final int averagePercentage;
    private final int passRate;
    private final int highest;

    public SubjectStats(String subjectName, long attempts, int averagePercentage, int passRate, int highest) {
        this.subjectName = subjectName;
        this.attempts = attempts;
        this.averagePercentage = averagePercentage;
        this.passRate = passRate;
        this.highest = highest;
    }

    public String getSubjectName() { return subjectName; }
    public long getAttempts() { return attempts; }
    public int getAveragePercentage() { return averagePercentage; }
    public int getPassRate() { return passRate; }
    public int getHighest() { return highest; }
}
