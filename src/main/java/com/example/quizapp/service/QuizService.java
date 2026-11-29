package com.example.quizapp.service;

import com.example.quizapp.dto.DashboardStats;
import com.example.quizapp.dto.QuestionForm;
import com.example.quizapp.dto.SubjectStats;
import com.example.quizapp.exception.ResourceNotFoundException;
import com.example.quizapp.model.*;
import com.example.quizapp.repository.*;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class QuizService {
    private final SubjectRepository subjects;
    private final QuestionRepository questions;
    private final ResultRepository results;
    private final UserRepository users;

    public QuizService(SubjectRepository subjects, QuestionRepository questions,
                       ResultRepository results, UserRepository users) {
        this.subjects = subjects;
        this.questions = questions;
        this.results = results;
        this.users = users;
    }

    // ------------------------------------------------------------ Subjects
    @Transactional(readOnly = true)
    public List<Subject> findSubjects() { return subjects.findAll(Sort.by("name")); }

    @Transactional(readOnly = true)
    public Subject getSubject(Long id) {
        return subjects.findById(id).orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
    }

    public Subject createSubject(String name, String description, int timeLimit, int passPercentage) {
        name = cleanSubject(name, timeLimit, passPercentage);
        if (subjects.existsByName(name)) throw new IllegalArgumentException("A subject with this name already exists");
        return subjects.save(new Subject(name, clean(description), timeLimit, passPercentage));
    }

    public void updateSubject(Long id, String name, String description, int timeLimit, int passPercentage) {
        Subject subject = getSubject(id);
        name = cleanSubject(name, timeLimit, passPercentage);
        if (subjects.existsByNameAndIdNot(name, id)) throw new IllegalArgumentException("A subject with this name already exists");
        subject.update(name, clean(description), timeLimit, passPercentage);
    }

    public void deleteSubject(Long id) {
        subjects.delete(getSubject(id));
    }

    private String cleanSubject(String name, int timeLimit, int passPercentage) {
        name = clean(name);
        if (name == null) throw new IllegalArgumentException("Subject name is required");
        if (name.length() > 100) throw new IllegalArgumentException("Subject name is too long (max 100)");
        if (timeLimit < 1 || timeLimit > 180) throw new IllegalArgumentException("Time limit must be between 1 and 180 minutes");
        if (passPercentage < 1 || passPercentage > 100) throw new IllegalArgumentException("Pass percentage must be between 1 and 100");
        return name;
    }

    // ----------------------------------------------------------- Questions
    @Transactional(readOnly = true)
    public Question getQuestion(Long id) {
        return questions.findById(id).orElseThrow(() -> new ResourceNotFoundException("Question not found"));
    }

    public void addQuestion(Long subjectId, QuestionForm form) {
        Subject subject = getSubject(subjectId);
        validate(form);
        Question q = new Question(subject);
        apply(q, form);
        subject.getQuestions().add(q);
        questions.save(q);
    }

    /** @return id of the subject the question belongs to */
    public Long updateQuestion(Long id, QuestionForm form) {
        Question q = getQuestion(id);
        validate(form);
        apply(q, form);
        return q.getSubject().getId();
    }

    /** @return id of the subject the question belonged to */
    public Long deleteQuestion(Long id) {
        Question q = getQuestion(id);
        Subject subject = q.getSubject();
        subject.getQuestions().remove(q);   // orphanRemoval deletes the row
        return subject.getId();
    }

    private void apply(Question q, QuestionForm f) {
        q.update(f.getText().trim(), f.getA().trim(), f.getB().trim(), f.getC().trim(), f.getD().trim(),
                f.getCorrect(), clean(f.getExplanation()));
    }

    private void validate(QuestionForm f) {
        if (isBlank(f.getText()) || isBlank(f.getA()) || isBlank(f.getB()) || isBlank(f.getC()) || isBlank(f.getD())) {
            throw new IllegalArgumentException("Question and all four options are required");
        }
        if (f.getText().trim().length() > 1000) throw new IllegalArgumentException("Question is too long (max 1000)");
        if (f.getCorrect() < 0 || f.getCorrect() > 3) throw new IllegalArgumentException("Select the correct answer");
        Set<String> distinct = new HashSet<>(List.of(f.getA().trim().toLowerCase(), f.getB().trim().toLowerCase(),
                f.getC().trim().toLowerCase(), f.getD().trim().toLowerCase()));
        if (distinct.size() < 4) throw new IllegalArgumentException("All four options must be different");
    }

    // ---------------------------------------------------------------- Quiz
    @Transactional(readOnly = true)
    public List<Question> buildQuiz(Subject subject) {
        List<Question> list = new ArrayList<>(subject.getQuestions());
        Collections.shuffle(list);
        return list;
    }

    /** Grades the submitted answers on the server, saves the result with a full answer snapshot. */
    public Result evaluate(String studentName, Long subjectId, Map<String, String> params, long secondsTaken) {
        Subject subject = getSubject(subjectId);
        if (subject.getQuestions().isEmpty()) throw new IllegalArgumentException("This subject has no questions");

        Result result = new Result(studentName, subject);
        int score = 0;
        for (Question q : subject.getQuestions()) {
            int selected = parseOption(params.get("q" + q.getId()));
            if (selected == q.getCorrect()) score++;
            result.addAnswer(new ResultAnswer(q, selected));
        }
        long maxSeconds = subject.getTimeLimitMinutes() * 60L;
        int taken = (int) Math.max(0, Math.min(secondsTaken, maxSeconds));
        result.finish(score, subject.getQuestions().size(), subject.getPassPercentage(), taken);
        return results.save(result);
    }

    private int parseOption(String raw) {
        if (raw == null) return -1;
        try {
            int v = Integer.parseInt(raw.trim());
            return (v >= 0 && v <= 3) ? v : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // ------------------------------------------------------------- Results
    @Transactional(readOnly = true)
    public Result getResult(Long id) {
        return results.findById(id).orElseThrow(() -> new ResourceNotFoundException("Result not found"));
    }

    @Transactional(readOnly = true)
    public List<Result> historyFor(String username) {
        return results.findByStudentNameOrderByTakenAtDesc(username);
    }

    @Transactional(readOnly = true)
    public List<Result> searchResults(Long subjectId, String student) {
        String needle = student == null ? "" : student.trim().toLowerCase();
        return results.findAllByOrderByTakenAtDesc().stream()
                .filter(r -> subjectId == null || subjectId.equals(r.getSubjectId()))
                .filter(r -> needle.isEmpty() || r.getStudentName().toLowerCase().contains(needle))
                .collect(Collectors.toList());
    }

    /** Best attempt of every student for one subject, top 10. */
    @Transactional(readOnly = true)
    public List<Result> leaderboard(Long subjectId) {
        Map<String, Result> best = new LinkedHashMap<>();
        for (Result r : results.findBySubjectIdOrderByPercentageDescTimeTakenSecondsAsc(subjectId)) {
            best.putIfAbsent(r.getStudentName(), r);   // list is already sorted best-first
        }
        return best.values().stream().limit(10).collect(Collectors.toList());
    }

    // ----------------------------------------------------------- Analytics
    @Transactional(readOnly = true)
    public DashboardStats stats() {
        List<Result> all = results.findAllByOrderByTakenAtDesc();
        long questionCount = subjects.findAll().stream().mapToLong(Subject::getQuestionCount).sum();

        List<SubjectStats> perSubject = all.stream()
                .collect(Collectors.groupingBy(Result::getSubjectName, TreeMap::new, Collectors.toList()))
                .entrySet().stream()
                .map(e -> new SubjectStats(e.getKey(), e.getValue().size(), average(e.getValue()),
                        passRate(e.getValue()), e.getValue().stream().mapToInt(Result::getPercentage).max().orElse(0)))
                .collect(Collectors.toList());

        return new DashboardStats(users.countByRole(Role.STUDENT), subjects.count(), questionCount, all.size(),
                average(all), passRate(all), perSubject, all.stream().limit(5).collect(Collectors.toList()));
    }

    public static int average(List<Result> list) {
        return (int) Math.round(list.stream().mapToInt(Result::getPercentage).average().orElse(0));
    }

    public static int passRate(List<Result> list) {
        if (list.isEmpty()) return 0;
        return (int) Math.round(list.stream().filter(Result::isPassed).count() * 100.0 / list.size());
    }

    // ----------------------------------------------------------------- CSV
    public String toCsv(List<Result> list) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        StringBuilder sb = new StringBuilder("Student,Subject,Score,Total,Percentage,Status,Time Taken,Date\n");
        for (Result r : list) {
            sb.append(csv(r.getStudentName())).append(',').append(csv(r.getSubjectName())).append(',')
              .append(r.getScore()).append(',').append(r.getTotal()).append(',')
              .append(r.getPercentage()).append("%,").append(r.isPassed() ? "PASS" : "FAIL").append(',')
              .append(r.getTimeTakenDisplay()).append(',').append(r.getTakenAt().format(fmt)).append('\n');
        }
        return sb.toString();
    }

    /** Escapes quotes and blocks spreadsheet formula injection (=, +, -, @). */
    private String csv(String value) {
        if (value == null) return "";
        if (!value.isEmpty() && "=+-@".indexOf(value.charAt(0)) >= 0) value = "'" + value;
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    // ------------------------------------------------------------- helpers
    private static boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
    private static String clean(String s) { return isBlank(s) ? null : s.trim(); }
}
