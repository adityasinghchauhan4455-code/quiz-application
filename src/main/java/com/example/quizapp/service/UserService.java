package com.example.quizapp.service;

import com.example.quizapp.model.Role;
import com.example.quizapp.model.User;
import com.example.quizapp.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.regex.Pattern;

@Service
@Transactional
public class UserService {
    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_.]{3,30}$");
    private static final int MIN_PASSWORD = 6;

    private final UserRepository users;
    private final PasswordEncoder encoder;

    public UserService(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    public User registerStudent(String username, String password, String confirm) {
        username = username == null ? "" : username.trim();
        if (!USERNAME.matcher(username).matches()) {
            throw new IllegalArgumentException("Username must be 3-30 characters (letters, numbers, _ or .)");
        }
        validatePassword(password, confirm);
        if (users.existsByUsername(username)) {
            throw new IllegalArgumentException("This username already exists");
        }
        return users.save(new User(username, encoder.encode(password), Role.STUDENT));
    }

    @Transactional(readOnly = true)
    public Optional<User> authenticate(String username, String password, Role role) {
        if (username == null || password == null) return Optional.empty();
        return users.findByUsername(username.trim())
                .filter(u -> u.getRole() == role)
                .filter(u -> encoder.matches(password, u.getPassword()));
    }

    public void changePassword(Long userId, String current, String next, String confirm) {
        User user = users.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (current == null || !encoder.matches(current, user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        validatePassword(next, confirm);
        user.setPassword(encoder.encode(next));
    }

    /** Called at startup: creates the teacher account if it does not exist. Password is stored hashed. */
    public void ensureTeacher(String username, String rawPassword) {
        if (!users.existsByUsername(username)) {
            users.save(new User(username, encoder.encode(rawPassword), Role.TEACHER));
        }
    }

    private void validatePassword(String password, String confirm) {
        if (password == null || password.length() < MIN_PASSWORD) {
            throw new IllegalArgumentException("Password must be at least " + MIN_PASSWORD + " characters");
        }
        if (!password.equals(confirm)) {
            throw new IllegalArgumentException("Passwords do not match");
        }
    }
}
