package com.example.quizapp.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ResultTest {

    private Result newResult() {
        Subject subject = new Subject("Java", null, 10, 40);
        return new Result("aditya", subject);
    }

    @Test
    void finish_calculatesPercentageAndPass() {
        Result r = newResult();
        r.finish(3, 4, 40, 125);
        assertEquals(75, r.getPercentage());
        assertTrue(r.isPassed());
        assertEquals("2m 5s", r.getTimeTakenDisplay());
    }

    @Test
    void finish_belowPassMarkFails() {
        Result r = newResult();
        r.finish(1, 5, 40, 30);
        assertEquals(20, r.getPercentage());
        assertFalse(r.isPassed());
    }

    @Test
    void finish_withNoQuestionsDoesNotDivideByZero() {
        Result r = newResult();
        r.finish(0, 0, 40, 0);
        assertEquals(0, r.getPercentage());
    }

    @Test
    void roleFromPath_isCaseInsensitive() {
        assertEquals(Role.TEACHER, Role.fromPath("Teacher"));
        assertEquals(Role.STUDENT, Role.fromPath("student"));
        assertNull(Role.fromPath("admin"));
    }
}
