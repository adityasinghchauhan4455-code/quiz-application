package com.example.quizapp.web;

import com.example.quizapp.config.AuthInterceptor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Starts the whole application (with an in-memory database) and tests security end to end. */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "quiz.seed-demo-data=false"
})
class SecurityFlowIntegrationTest {

    @Autowired
    private MockMvc mvc;

    private MockHttpSession sessionWithToken() {
        MockHttpSession s = new MockHttpSession();
        s.setAttribute(AuthInterceptor.SESSION_CSRF, "test-token");
        return s;
    }

    @Test
    void homePageLoads() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
    }

    @Test
    void teacherPageRedirectsWhenNotLoggedIn() throws Exception {
        mvc.perform(get("/teacher")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/"));
        mvc.perform(get("/student")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/"));
    }

    @Test
    void postWithoutCsrfTokenIsRejected() throws Exception {
        mvc.perform(post("/login/student").param("username", "x").param("password", "y"))
                .andExpect(status().isForbidden());
    }

    @Test
    void wrongPasswordShowsErrorAndStaysOnLogin() throws Exception {
        mvc.perform(post("/login/teacher").session(sessionWithToken()).param("_csrf", "test-token")
                        .param("username", "teacher").param("password", "wrong"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(model().attributeExists("error"));
    }

    @Test
    void teacherCanLoginAndOpenDashboard() throws Exception {
        MockHttpSession session = sessionWithToken();
        mvc.perform(post("/login/teacher").session(session).param("_csrf", "test-token")
                        .param("username", "teacher").param("password", "admin123"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/teacher"));

        mvc.perform(get("/teacher").session(session)).andExpect(status().isOk()).andExpect(view().name("teacher/dashboard"));
        // a teacher must NOT be able to open student pages
        mvc.perform(get("/student").session(session)).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/"));
    }

    @Test
    void studentRegisterLoginAndOpenDashboard() throws Exception {
        MockHttpSession session = sessionWithToken();
        mvc.perform(post("/register").session(session).param("_csrf", "test-token")
                        .param("username", "stud_one").param("password", "secret1").param("confirm", "secret1"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login/student"));

        mvc.perform(post("/login/student").session(session).param("_csrf", "test-token")
                        .param("username", "stud_one").param("password", "secret1"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/student"));

        mvc.perform(get("/student").session(session)).andExpect(status().isOk()).andExpect(view().name("student/dashboard"));
        mvc.perform(get("/teacher").session(session)).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/"));
    }
}
