package com.example.quizapp.config;

import com.example.quizapp.dto.SessionUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;

/**
 * Runs before every controller method.
 *  1. CSRF protection: every POST must carry the secret token stored in the session.
 *  2. Role protection: /teacher/** only for teachers, /student/** only for students.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {
    public static final String SESSION_USER = "sessionUser";
    public static final String SESSION_CSRF = "csrfToken";

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
        HttpSession session = req.getSession(true);

        String token = (String) session.getAttribute(SESSION_CSRF);
        if (token == null) {
            token = UUID.randomUUID().toString();
            session.setAttribute(SESSION_CSRF, token);
        }

        if ("POST".equalsIgnoreCase(req.getMethod())) {
            String sent = req.getParameter("_csrf");
            if (sent == null || !MessageDigest.isEqual(token.getBytes(StandardCharsets.UTF_8), sent.getBytes(StandardCharsets.UTF_8))) {
                res.sendError(HttpServletResponse.SC_FORBIDDEN);
                return false;
            }
        }

        String path = req.getRequestURI().substring(req.getContextPath().length());
        SessionUser user = (SessionUser) session.getAttribute(SESSION_USER);
        boolean denied = (path.startsWith("/teacher") && (user == null || !user.isTeacher()))
                || (path.startsWith("/student") && (user == null || !user.isStudent()));
        if (denied) {
            res.sendRedirect(req.getContextPath() + "/");
            return false;
        }
        return true;
    }
}
