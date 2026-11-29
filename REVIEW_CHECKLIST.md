# Rubric → Evidence (Java Web Based Projects)

| Rubric item | Marks | Where to show it |
|---|---|---|
| **Code Quality & Testing** | 10 | Layered packages (model / repository / service / controller / config), private fields + getters, enum `Role`, validation, BCrypt, CSRF interceptor. Tests: `mvn test` → `ResultTest`, `UserServiceTest`, `QuizServiceTest`, `SecurityFlowIntegrationTest` |
| **Teamwork & Collaboration** | 5 | GitHub: commits from all members, branches, pull requests, `GITHUB_GUIDE.md`, team table in `README.md` |
| **Innovation / Extra Effort** | 2 | Server-side timer with auto-submit, answer review with explanations, leaderboard, analytics chart, CSV export, dark mode |

## Demo order (5 minutes)
1. Teacher login → dashboard statistics → add a question with an explanation
2. Student register → take a timed quiz → show progress bar and navigator
3. Result page: percentage, pass/fail, answer review
4. Leaderboard, then teacher Results page: filter + CSV export
5. Show `mvn test` running green, then the GitHub repo (contributors, commits)
6. H2 console: show the password column is a BCrypt hash
