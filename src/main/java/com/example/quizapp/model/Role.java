package com.example.quizapp.model;

public enum Role {
    TEACHER, STUDENT;

    /** "teacher" / "student" - used in URLs. */
    public String path() { return name().toLowerCase(); }

    public static Role fromPath(String value) {
        for (Role r : values()) {
            if (r.path().equalsIgnoreCase(value)) return r;
        }
        return null;
    }
}
