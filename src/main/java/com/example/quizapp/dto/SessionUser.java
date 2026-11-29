package com.example.quizapp.dto;

import com.example.quizapp.model.Role;
import com.example.quizapp.model.User;
import java.io.Serializable;

/** Small object kept in the HTTP session (instead of the whole User entity with its password hash). */
public class SessionUser implements Serializable {
    private final Long id;
    private final String username;
    private final Role role;

    public SessionUser(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.role = user.getRole();
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public Role getRole() { return role; }
    public boolean isTeacher() { return role == Role.TEACHER; }
    public boolean isStudent() { return role == Role.STUDENT; }
}
