package com.example.quizapp.service;

import com.example.quizapp.model.Role;
import com.example.quizapp.model.User;
import com.example.quizapp.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserServiceTest {

    private UserRepository repo;
    private PasswordEncoder encoder;
    private UserService service;

    @BeforeEach
    void setUp() {
        repo = mock(UserRepository.class);
        encoder = new BCryptPasswordEncoder();
        service = new UserService(repo, encoder);
    }

    @Test
    void register_savesHashedPassword() {
        when(repo.existsByUsername("aditya")).thenReturn(false);
        when(repo.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        service.registerStudent("aditya", "secret1", "secret1");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(repo).save(captor.capture());
        User saved = captor.getValue();
        assertEquals(Role.STUDENT, saved.getRole());
        assertNotEquals("secret1", saved.getPassword());          // not plain text
        assertTrue(encoder.matches("secret1", saved.getPassword())); // but matches the hash
    }

    @Test
    void register_rejectsDuplicateUsername() {
        when(repo.existsByUsername("aditya")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> service.registerStudent("aditya", "secret1", "secret1"));
        verify(repo, never()).save(any());
    }

    @Test
    void register_rejectsBadInput() {
        assertThrows(IllegalArgumentException.class, () -> service.registerStudent("ab", "secret1", "secret1"));        // short name
        assertThrows(IllegalArgumentException.class, () -> service.registerStudent("good_name", "123", "123"));          // short password
        assertThrows(IllegalArgumentException.class, () -> service.registerStudent("good_name", "secret1", "secret2")); // mismatch
        assertThrows(IllegalArgumentException.class, () -> service.registerStudent("bad name!", "secret1", "secret1")); // illegal chars
    }

    @Test
    void authenticate_checksPasswordAndRole() {
        User user = new User("aditya", encoder.encode("secret1"), Role.STUDENT);
        when(repo.findByUsername("aditya")).thenReturn(Optional.of(user));

        assertTrue(service.authenticate("aditya", "secret1", Role.STUDENT).isPresent());
        assertFalse(service.authenticate("aditya", "wrong", Role.STUDENT).isPresent());
        assertFalse(service.authenticate("aditya", "secret1", Role.TEACHER).isPresent()); // student cannot use teacher login
        assertFalse(service.authenticate(null, null, Role.STUDENT).isPresent());
    }

    @Test
    void ensureTeacher_createsOnlyWhenMissing() {
        when(repo.existsByUsername("teacher")).thenReturn(false);
        service.ensureTeacher("teacher", "admin123");
        verify(repo, times(1)).save(any(User.class));

        reset(repo);
        when(repo.existsByUsername("teacher")).thenReturn(true);
        service.ensureTeacher("teacher", "admin123");
        verify(repo, never()).save(any(User.class));
    }
}
