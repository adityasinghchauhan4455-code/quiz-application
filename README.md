# 🎓 QuizMaster - Online Quiz Application (v2)

A role-based quiz web application built with **Spring Boot, Spring Data JPA, Thymeleaf and H2/MySQL**.
Teachers create subjects and questions; students take timed quizzes, see detailed answer reviews and compete on a leaderboard.

## Features

**Teacher**
- Secure login, dashboard with live statistics (students, subjects, questions, attempts, average score, pass rate)
- Performance-by-subject bar chart
- Create / edit / delete subjects (with **time limit** and **pass percentage** per subject)
- Add / **edit** / delete questions, with an optional **explanation** for each answer
- View all results, **filter** by subject / student name, open any attempt for a full review
- **Export results to CSV**

**Student**
- Register / login, change password
- **Timed quiz** (server-side timer, auto-submit when time ends, refresh cannot reset the timer)
- Live progress bar, question navigator, unanswered-question warning
- Result page with percentage, PASS/FAIL, time taken and **answer review** (your answer vs correct answer + explanation)
- Personal stats (attempts, average, best score) and history
- **Leaderboard** per subject (best attempt of every student)

**General:** responsive design (mobile friendly), **dark mode**, custom error page.

## Security improvements
| Area | What was done |
|---|---|
| Passwords | Hashed with **BCrypt** (never stored as plain text) |
| CSRF | Every POST form carries a secret session token, verified in `AuthInterceptor` |
| Authorization | `/teacher/**` and `/student/**` protected centrally by an interceptor (role check) |
| Session | New session id after login (session-fixation protection); session object holds no password |
| Validation | Server-side validation of usernames, passwords, subjects and questions |
| Grading | Done on the **server** from the database - the browser only sends chosen options |
| CSV export | Protected against spreadsheet formula injection |
| Data access | Students can only open their own results |

## Architecture (layered)
```
com.example.quizapp
 ├─ QuizApplication            main class
 ├─ model/        Role, User, Subject, Question, Result, ResultAnswer   (JPA entities, private fields + getters)
 ├─ repository/   UserRepository, SubjectRepository, QuestionRepository, ResultRepository  (Spring Data JPA)
 ├─ service/      UserService, QuizService      (all business logic)
 ├─ controller/   AuthController, TeacherController, StudentController, GlobalControllerAdvice
 ├─ dto/          SessionUser, QuestionForm, DashboardStats, SubjectStats
 ├─ config/       SecurityConfig, AuthInterceptor, WebConfig, DataSeeder
 └─ exception/    ResourceNotFoundException
```
Request flow: **Browser → Controller → Service → Repository → Database**, and back through a Thymeleaf template.

## Database design (ER)
```
users(id, username UNIQUE, password[hash], role, created_at)
subject(id, name UNIQUE, description, time_limit_minutes, pass_percentage)
question(id, subject_id FK → subject, question_text, option_a..d, correct, explanation)      Subject 1 ──── * Question
results(id, student_name, subject_id, subject_name, score, total, percentage, passed, time_taken_seconds, taken_at)
result_answers(id, result_id FK → results, question_text, option_a..d, correct_option, selected_option, explanation)   Result 1 ──── * ResultAnswer
```
`results` keeps a *snapshot* of questions/answers, so history stays correct even if the teacher later edits or deletes a question or subject.

## How to run
Requirements: **JDK 17+** and **Maven 3.8+** (or open the folder in IntelliJ / Eclipse / VS Code as a Maven project).

```bash
mvn spring-boot:run
```
Open **http://localhost:8080**

| Role | Login |
|---|---|
| Teacher | username `teacher`, password `admin123` (change in `application.properties`) |
| Student | click *Student Login → Create an account* |

A demo subject **"Java Basics"** (5 questions) is created on first run. Disable with `quiz.seed-demo-data=false`.

H2 console (for demo/viva): http://localhost:8080/h2-console → JDBC URL `jdbc:h2:file:./quizdb_v2`, user `sa`, empty password.

### Use MySQL instead of H2
In `src/main/resources/application.properties` replace the three H2 datasource lines with the commented MySQL lines and put your password. The MySQL driver is already in `pom.xml`.

## Migrating from the old project
The database file is now `quizdb_v2` (old `quizdb` file is untouched), because passwords are now hashed and roles are an enum - old rows would not work. Re-create subjects/questions from the teacher dashboard.

## Testing
Automated tests live in `src/test/java` (JUnit 5 + Mockito + Spring MockMvc):

| Test class | Type | What it checks |
|---|---|---|
| `ResultTest` | Unit | percentage / pass-fail calculation, divide-by-zero safety, `Role` parsing |
| `UserServiceTest` | Unit (Mockito) | BCrypt hashing on register, duplicate / invalid input rejected, login checks password **and** role |
| `QuizServiceTest` | Unit (Mockito) | server-side grading, unanswered / invalid answers, time cap, subject & question validation, leaderboard (best attempt only), average & pass rate, CSV injection protection |
| `SecurityFlowIntegrationTest` | Integration (MockMvc + in-memory H2) | POST without CSRF token is blocked (403), role-based access, teacher login, student register → login → dashboard |

Run all tests:
```bash
mvn test
```

## Team & Collaboration
See **GITHUB_GUIDE.md** for the branching strategy, commit conventions and a ready-made work split.
| Member | Responsibility |
|---|---|
| Aditya Singh Chauhan | Backend core (entities, repositories, QuizService: grading, timer, leaderboard, CSV export) and UI (Thymeleaf templates, CSS, dark mode, quiz timer JavaScript) |
| Anushka | Login/register logic (UserService), controllers, security (BCrypt, CSRF, AuthInterceptor, role-based access) |
| Ashish Kumar Attri | Testing (JUnit, Mockito, MockMvc), documentation, README, demo and presentation |


## Tech stack
Java 17 · Spring Boot 3.3 · Spring MVC · Spring Data JPA (Hibernate) · Thymeleaf · H2 / MySQL · BCrypt (spring-security-crypto) · HTML5 / CSS3 / vanilla JavaScript
