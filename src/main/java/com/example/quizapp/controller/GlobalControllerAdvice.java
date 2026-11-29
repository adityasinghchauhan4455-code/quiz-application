package com.example.quizapp.controller;

import com.example.quizapp.config.AuthInterceptor;
import com.example.quizapp.dto.SessionUser;
import com.example.quizapp.exception.ResourceNotFoundException;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.ModelAndView;

/** Adds the logged-in user and CSRF token to every page, and handles "not found" errors in one place. */
@ControllerAdvice
public class GlobalControllerAdvice {

    @ModelAttribute("currentUser")
    public SessionUser currentUser(HttpSession session) {
        return (SessionUser) session.getAttribute(AuthInterceptor.SESSION_USER);
    }

    @ModelAttribute("csrfToken")
    public String csrfToken(HttpSession session) {
        return (String) session.getAttribute(AuthInterceptor.SESSION_CSRF);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ModelAndView notFound(ResourceNotFoundException ex, HttpSession session) {
        ModelAndView mv = new ModelAndView("error");
        mv.setStatus(HttpStatus.NOT_FOUND);
        mv.addObject("status", 404);
        mv.addObject("message", ex.getMessage());
        mv.addObject("currentUser", currentUser(session));
        mv.addObject("csrfToken", csrfToken(session));
        return mv;
    }
}
