package com.example.quizapp.controller;

import com.example.quizapp.config.AuthInterceptor;
import com.example.quizapp.dto.SessionUser;
import com.example.quizapp.exception.ResourceNotFoundException;
import com.example.quizapp.model.Role;
import com.example.quizapp.model.User;
import com.example.quizapp.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class AuthController {
    private final UserService userService;

    public AuthController(UserService userService) { this.userService = userService; }

    @GetMapping("/")
    public String home(HttpSession session) {
        SessionUser user = (SessionUser) session.getAttribute(AuthInterceptor.SESSION_USER);
        return user == null ? "index" : "redirect:/" + user.getRole().path();
    }

    @GetMapping("/login/{role}")
    public String loginForm(@PathVariable String role, Model model) {
        model.addAttribute("role", requireRole(role).path());
        return "login";
    }

    @PostMapping("/login/{role}")
    public String login(@PathVariable String role, @RequestParam String username, @RequestParam String password,
                        HttpServletRequest request, Model model) {
        Role r = requireRole(role);
        Optional<User> user = userService.authenticate(username, password, r);
        if (user.isPresent()) {
            request.changeSessionId();   // new session id after login (prevents session fixation)
            request.getSession().setAttribute(AuthInterceptor.SESSION_USER, new SessionUser(user.get()));
            return "redirect:/" + r.path();
        }
        model.addAttribute("role", r.path());
        model.addAttribute("error", "Invalid username or password");
        return "login";
    }

    @GetMapping("/register")
    public String registerForm() { return "register"; }

    @PostMapping("/register")
    public String register(@RequestParam String username, @RequestParam String password,
                           @RequestParam String confirm, Model model, RedirectAttributes ra) {
        try {
            userService.registerStudent(username, password, confirm);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("username", username);
            return "register";
        }
        ra.addFlashAttribute("success", "Account created. Please log in.");
        return "redirect:/login/student";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    private Role requireRole(String role) {
        Role r = Role.fromPath(role);
        if (r == null) throw new ResourceNotFoundException("Page not found");
        return r;
    }
}
