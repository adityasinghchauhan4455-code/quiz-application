package com.example.quizapp.config;

import com.example.quizapp.dto.QuestionForm;
import com.example.quizapp.model.Subject;
import com.example.quizapp.service.QuizService;
import com.example.quizapp.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Runs once at startup: creates the teacher account and (optionally) a small demo subject. */
@Component
public class DataSeeder implements CommandLineRunner {
    private final UserService userService;
    private final QuizService quizService;

    @Value("${quiz.teacher.username:teacher}") private String teacherUsername;
    @Value("${quiz.teacher.password:admin123}") private String teacherPassword;
    @Value("${quiz.seed-demo-data:true}") private boolean seedDemo;

    public DataSeeder(UserService userService, QuizService quizService) {
        this.userService = userService;
        this.quizService = quizService;
    }

    @Override
    public void run(String... args) {
        userService.ensureTeacher(teacherUsername, teacherPassword);
        if (seedDemo && quizService.findSubjects().isEmpty()) {
            Subject java = quizService.createSubject("Java Basics", "Core Java fundamentals", 5, 40);
            add(java, "Which keyword is used to inherit a class in Java?", "extends", "implements", "inherits", "super", 0,
                    "A class inherits another class with 'extends'. 'implements' is used for interfaces.");
            add(java, "Which of these is NOT a primitive data type?", "int", "boolean", "String", "char", 2,
                    "String is a class (reference type), not a primitive.");
            add(java, "What is the default value of an int instance variable?", "null", "0", "1", "undefined", 1,
                    "Numeric instance variables default to 0.");
            add(java, "Which collection does NOT allow duplicate elements?", "ArrayList", "LinkedList", "HashSet", "Vector", 2,
                    "A Set (like HashSet) stores only unique elements.");
            add(java, "Which method is the entry point of a Java program?", "start()", "main()", "run()", "init()", 1,
                    "The JVM starts execution from public static void main(String[] args).");
        }
    }

    private void add(Subject s, String text, String a, String b, String c, String d, int correct, String why) {
        QuestionForm f = new QuestionForm();
        f.setText(text); f.setA(a); f.setB(b); f.setC(c); f.setD(d); f.setCorrect(correct); f.setExplanation(why);
        quizService.addQuestion(s.getId(), f);
    }
}
