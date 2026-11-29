package com.example.quizapp.controller;

import com.example.quizapp.config.AuthInterceptor;
import com.example.quizapp.dto.SessionUser;
import com.example.quizapp.exception.ResourceNotFoundException;
import com.example.quizapp.model.Result;
import com.example.quizapp.model.Subject;
import com.example.quizapp.service.QuizService;
import com.example.quizapp.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/student")
public class StudentController {
    private final QuizService quiz;
    private final UserService userService;

    public StudentController(QuizService quiz, UserService userService) {
        this.quiz = quiz;
        this.userService = userService;
    }

    private SessionUser user(HttpSession s) { return (SessionUser) s.getAttribute(AuthInterceptor.SESSION_USER); }
    private String startKey(Long subjectId) { return "quizStart_" + subjectId; }

    // ------------------------------------------------------------ Dashboard
    @GetMapping
    public String dashboard(HttpSession session, Model model) {
        SessionUser u = user(session);
        List<Result> history = quiz.historyFor(u.getUsername());
        model.addAttribute("name", u.getUsername());
        model.addAttribute("subjects", quiz.findSubjects());
        model.addAttribute("results", history);
        model.addAttribute("attempts", history.size());
        model.addAttribute("average", QuizService.average(history));
        model.addAttribute("best", history.stream().mapToInt(Result::getPercentage).max().orElse(0));
        return "student/dashboard";
    }

    // ------------------------------------------------------------------ Quiz
    @GetMapping("/quiz/{id}")
    public String startQuiz(@PathVariable Long id, HttpSession session, Model model, RedirectAttributes ra) {
        Subject subject = quiz.getSubject(id);
        if (subject.getQuestions().isEmpty()) {
            ra.addFlashAttribute("error", "This subject has no questions yet");
            return "redirect:/student";
        }
        // The start time is kept on the SERVER, so refreshing the page cannot reset the timer.
        long limit = subject.getTimeLimitMinutes() * 60L;
        long now = System.currentTimeMillis();
        Long started = (Long) session.getAttribute(startKey(id));
        if (started == null || (now - started) / 1000 >= limit) {
            started = now;
            session.setAttribute(startKey(id), started);
        }
        long remaining = Math.max(1, limit - (now - started) / 1000);

        model.addAttribute("subject", subject);
        model.addAttribute("questions", quiz.buildQuiz(subject));
        model.addAttribute("remainingSeconds", remaining);
        return "student/quiz";
    }

    @PostMapping("/quiz/{id}/cancel")
    public String cancel(@PathVariable Long id, HttpSession session) {
        session.removeAttribute(startKey(id));
        return "redirect:/student";
    }

    @PostMapping("/quiz/{id}")
    public String submit(@PathVariable Long id, @RequestParam Map<String, String> params,
                         HttpSession session, RedirectAttributes ra) {
        Long started = (Long) session.getAttribute(startKey(id));
        if (started == null) {
            ra.addFlashAttribute("error", "Quiz session not found. Please start the quiz again.");
            return "redirect:/student";
        }
        session.removeAttribute(startKey(id));   // one start = one submission (refresh cannot re-submit)
        long elapsed = (System.currentTimeMillis() - started) / 1000;
        Result result = quiz.evaluate(user(session).getUsername(), id, params, elapsed);
        return "redirect:/student/result/" + result.getId();
    }

    // ---------------------------------------------------------------- Result
    @GetMapping("/result/{id}")
    public String result(@PathVariable Long id, HttpSession session, Model model) {
        Result result = quiz.getResult(id);
        if (!result.getStudentName().equals(user(session).getUsername())) {
            throw new ResourceNotFoundException("Result not found");   // students can only see their own results
        }
        model.addAttribute("result", result);
        model.addAttribute("backUrl", "/student");
        return "shared/result";
    }

    // ----------------------------------------------------------- Leaderboard
    @GetMapping("/leaderboard")
    public String leaderboard(@RequestParam(required = false) Long subject, Model model) {
        List<Subject> subjects = quiz.findSubjects();
        Long selected = subject != null ? subject : (subjects.isEmpty() ? null : subjects.get(0).getId());
        model.addAttribute("subjects", subjects);
        model.addAttribute("selected", selected);
        model.addAttribute("entries", selected == null ? List.of() : quiz.leaderboard(selected));
        return "student/leaderboard";
    }

    // --------------------------------------------------------------- Profile
    @GetMapping("/profile")
    public String profile() { return "student/profile"; }

    @PostMapping("/profile/password")
    public String changePassword(@RequestParam String current, @RequestParam String next,
                                 @RequestParam String confirm, HttpSession session, RedirectAttributes ra) {
        try {
            userService.changePassword(user(session).getId(), current, next, confirm);
            ra.addFlashAttribute("success", "Password changed successfully");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/student/profile";
    }
}
