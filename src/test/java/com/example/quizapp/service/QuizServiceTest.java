package com.example.quizapp.service;

import com.example.quizapp.dto.QuestionForm;
import com.example.quizapp.exception.ResourceNotFoundException;
import com.example.quizapp.model.Question;
import com.example.quizapp.model.Result;
import com.example.quizapp.model.Subject;
import com.example.quizapp.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class QuizServiceTest {

    private SubjectRepository subjects;
    private QuestionRepository questions;
    private ResultRepository results;
    private QuizService service;
    private Subject java;

    @BeforeEach
    void setUp() {
        subjects = mock(SubjectRepository.class);
        questions = mock(QuestionRepository.class);
        results = mock(ResultRepository.class);
        service = new QuizService(subjects, questions, results, mock(UserRepository.class));

        // Subject "Java": 3 questions (ids 1,2,3), correct answers are A, B, C. Pass mark 40%, 5 minutes.
        java = new Subject("Java", "desc", 5, 40);
        ReflectionTestUtils.setField(java, "id", 1L);
        for (int i = 0; i < 3; i++) {
            Question q = new Question(java);
            q.update("Q" + i, "a" + i, "b" + i, "c" + i, "d" + i, i, null);
            ReflectionTestUtils.setField(q, "id", (long) (i + 1));
            java.getQuestions().add(q);
        }
        when(subjects.findById(1L)).thenReturn(Optional.of(java));
        when(results.save(any(Result.class))).thenAnswer(i -> i.getArgument(0));
    }

    // ------------------------------------------------------------ grading
    @Test
    void evaluate_gradesOnServerAndSavesSnapshot() {
        // q1 correct (0), q2 wrong (0 instead of 1), q3 unanswered
        Result r = service.evaluate("aditya", 1L, Map.of("q1", "0", "q2", "0"), 60);

        assertEquals(1, r.getScore());
        assertEquals(3, r.getTotal());
        assertEquals(33, r.getPercentage());
        assertFalse(r.isPassed());                 // 33% < 40%
        assertEquals(3, r.getAnswers().size());    // one snapshot per question
        assertEquals(-1, r.getAnswers().get(2).getSelectedOption()); // unanswered
    }

    @Test
    void evaluate_allCorrectPasses() {
        Result r = service.evaluate("aditya", 1L, Map.of("q1", "0", "q2", "1", "q3", "2"), 30);
        assertEquals(100, r.getPercentage());
        assertTrue(r.isPassed());
    }

    @Test
    void evaluate_ignoresInvalidAnswers() {
        Result r = service.evaluate("aditya", 1L, Map.of("q1", "9", "q2", "abc", "q3", "-5"), 10);
        assertEquals(0, r.getScore());
    }

    @Test
    void evaluate_capsTimeAtSubjectLimit() {
        Result r = service.evaluate("aditya", 1L, Map.of(), 99999);
        assertEquals(5 * 60, r.getTimeTakenSeconds());
    }

    @Test
    void evaluate_unknownSubjectThrows() {
        when(subjects.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.evaluate("a", 99L, Map.of(), 1));
    }

    // ------------------------------------------------------------ subjects
    @Test
    void createSubject_rejectsDuplicateAndBadValues() {
        when(subjects.existsByName("Java")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> service.createSubject("Java", null, 10, 40));
        assertThrows(IllegalArgumentException.class, () -> service.createSubject("  ", null, 10, 40));
        assertThrows(IllegalArgumentException.class, () -> service.createSubject("New", null, 0, 40));
        assertThrows(IllegalArgumentException.class, () -> service.createSubject("New", null, 10, 101));
    }

    @Test
    void createSubject_savesTrimmedName() {
        when(subjects.existsByName("Maths")).thenReturn(false);
        when(subjects.save(any(Subject.class))).thenAnswer(i -> i.getArgument(0));
        Subject s = service.createSubject("  Maths ", "", 15, 50);
        assertEquals("Maths", s.getName());
        assertNull(s.getDescription());          // blank description stored as null
        assertEquals(15, s.getTimeLimitMinutes());
    }

    // ----------------------------------------------------------- questions
    private QuestionForm form(String text, String a, String b, String c, String d, int correct) {
        QuestionForm f = new QuestionForm();
        f.setText(text); f.setA(a); f.setB(b); f.setC(c); f.setD(d); f.setCorrect(correct);
        return f;
    }

    @Test
    void addQuestion_validatesInput() {
        assertThrows(IllegalArgumentException.class, () -> service.addQuestion(1L, form("", "a", "b", "c", "d", 0)));        // empty question
        assertThrows(IllegalArgumentException.class, () -> service.addQuestion(1L, form("Q", "a", "a", "c", "d", 0)));       // duplicate options
        assertThrows(IllegalArgumentException.class, () -> service.addQuestion(1L, form("Q", "a", "b", "c", "d", 7)));       // bad correct index
    }

    @Test
    void addQuestion_addsToSubject() {
        service.addQuestion(1L, form("New Q", "a", "b", "c", "d", 2));
        assertEquals(4, java.getQuestionCount());
    }

    // --------------------------------------------------------- leaderboard
    @Test
    void leaderboard_keepsOnlyBestAttemptPerStudent() {
        Result a90 = result("alice", 90, 100);
        Result b80 = result("bob", 80, 100);
        Result a50 = result("alice", 50, 100);
        // repository returns best-first
        when(results.findBySubjectIdOrderByPercentageDescTimeTakenSecondsAsc(1L)).thenReturn(List.of(a90, b80, a50));

        List<Result> board = service.leaderboard(1L);
        assertEquals(2, board.size());
        assertSame(a90, board.get(0));
        assertSame(b80, board.get(1));
    }

    private Result result(String student, int score, int total) {
        Result r = new Result(student, java);
        r.finish(score, total, 40, 60);
        return r;
    }

    // ----------------------------------------------------------- analytics
    @Test
    void averageAndPassRate() {
        List<Result> list = List.of(result("a", 100, 100), result("b", 50, 100), result("c", 20, 100));
        assertEquals(57, QuizService.average(list));      // (100+50+20)/3 = 56.67
        assertEquals(67, QuizService.passRate(list));     // 2 of 3 passed
        assertEquals(0, QuizService.passRate(List.of()));
    }

    // ----------------------------------------------------------------- CSV
    @Test
    void csv_escapesQuotesAndBlocksFormulaInjection() {
        Result evil = result("=cmd|' /C calc'!A0", 1, 1);
        Result quote = result("Ali \"Ace\"", 1, 1);
        String csv = service.toCsv(List.of(evil, quote));

        assertTrue(csv.startsWith("Student,Subject,Score"));
        assertTrue(csv.contains("\"'=cmd"));            // formula neutralised with a leading '
        assertTrue(csv.contains("\"Ali \"\"Ace\"\"\"")); // quotes doubled
    }
}
