package com.example.quizapp.controller;

import com.example.quizapp.dto.QuestionForm;
import com.example.quizapp.model.Question;
import com.example.quizapp.model.Result;
import com.example.quizapp.service.QuizService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Controller
@RequestMapping("/teacher")
public class TeacherController {
    private final QuizService quiz;

    public TeacherController(QuizService quiz) { this.quiz = quiz; }

    // ------------------------------------------------------------ Dashboard
    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("stats", quiz.stats());
        model.addAttribute("subjects", quiz.findSubjects());
        return "teacher/dashboard";
    }

    // -------------------------------------------------------------- Subjects
    @PostMapping("/subject")
    public String addSubject(@RequestParam String name, @RequestParam(required = false) String description,
                             @RequestParam(defaultValue = "10") int timeLimit,
                             @RequestParam(defaultValue = "40") int passPercentage, RedirectAttributes ra) {
        try {
            quiz.createSubject(name, description, timeLimit, passPercentage);
            ra.addFlashAttribute("success", "Subject added");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/teacher";
    }

    @PostMapping("/subject/{id}/update")
    public String updateSubject(@PathVariable Long id, @RequestParam String name,
                                @RequestParam(required = false) String description,
                                @RequestParam int timeLimit, @RequestParam int passPercentage, RedirectAttributes ra) {
        try {
            quiz.updateSubject(id, name, description, timeLimit, passPercentage);
            ra.addFlashAttribute("success", "Subject settings saved");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/teacher/subject/" + id;
    }

    @PostMapping("/subject/{id}/delete")
    public String deleteSubject(@PathVariable Long id, RedirectAttributes ra) {
        quiz.deleteSubject(id);
        ra.addFlashAttribute("success", "Subject deleted");
        return "redirect:/teacher";
    }

    // ------------------------------------------------------------- Questions
    @GetMapping("/subject/{id}")
    public String questions(@PathVariable Long id, Model model) {
        model.addAttribute("subject", quiz.getSubject(id));
        return "teacher/questions";
    }

    @PostMapping("/subject/{id}/question")
    public String addQuestion(@PathVariable Long id, @ModelAttribute QuestionForm form, RedirectAttributes ra) {
        try {
            quiz.addQuestion(id, form);
            ra.addFlashAttribute("success", "Question added");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/teacher/subject/" + id;
    }

    @GetMapping("/question/{id}/edit")
    public String editQuestion(@PathVariable Long id, Model model) {
        Question q = quiz.getQuestion(id);
        model.addAttribute("question", q);
        model.addAttribute("subjectId", q.getSubject().getId());
        return "teacher/question-edit";
    }

    @PostMapping("/question/{id}/update")
    public String updateQuestion(@PathVariable Long id, @ModelAttribute QuestionForm form, RedirectAttributes ra) {
        try {
            Long subjectId = quiz.updateQuestion(id, form);
            ra.addFlashAttribute("success", "Question updated");
            return "redirect:/teacher/subject/" + subjectId;
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/teacher/question/" + id + "/edit";
        }
    }

    @PostMapping("/question/{id}/delete")
    public String deleteQuestion(@PathVariable Long id, RedirectAttributes ra) {
        Long subjectId = quiz.deleteQuestion(id);
        ra.addFlashAttribute("success", "Question deleted");
        return "redirect:/teacher/subject/" + subjectId;
    }

    // --------------------------------------------------------------- Results
    @GetMapping("/results")
    public String results(@RequestParam(required = false) Long subject,
                          @RequestParam(required = false) String student, Model model) {
        List<Result> list = quiz.searchResults(subject, student);
        model.addAttribute("results", list);
        model.addAttribute("subjects", quiz.findSubjects());
        model.addAttribute("subjectId", subject);
        model.addAttribute("student", student);
        model.addAttribute("average", QuizService.average(list));
        model.addAttribute("passRate", QuizService.passRate(list));
        return "teacher/results";
    }

    @GetMapping("/results/export")
    public ResponseEntity<byte[]> export(@RequestParam(required = false) Long subject,
                                         @RequestParam(required = false) String student) {
        String csv = quiz.toCsv(quiz.searchResults(subject, student));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=quiz-results.csv")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }

    @GetMapping("/results/{id}")
    public String resultDetail(@PathVariable Long id, Model model) {
        model.addAttribute("result", quiz.getResult(id));
        model.addAttribute("backUrl", "/teacher/results");
        model.addAttribute("teacherView", true);
        return "shared/result";
    }
}
