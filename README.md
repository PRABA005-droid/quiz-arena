# 🎮 Quiz Arena

A full-stack **Quiz Battle** web game — dark, glowing, game-HUD styled frontend
(HTML5/CSS3/vanilla JS) backed by a **Java 17 + Spring Boot** REST API talking to
**MySQL** through Spring JDBC. No React, no Angular, no build tooling on the frontend —
just a Maven project you extract and run.

## Technologies

| Layer        | Tech                                   |
|--------------|-----------------------------------------|
| Frontend     | HTML5, CSS3, Vanilla JavaScript          |
| Backend      | Java 17, Spring Boot 3.3, Spring Web     |
| Database     | MySQL 8                                  |
| DB access    | Spring JDBC (`JdbcTemplate`, parameterized queries) |
| Build tool   | Maven                                    |
| Architecture | Controller → Service → Repository → MySQL |

## Requirements

- Java 17+
- Maven 3.8+
- MySQL 8 (running locally or reachable over the network)

## 1. Database Setup

Create the database and load the schema + sample data:

```bash
mysql -u root -p -e "CREATE DATABASE quiz_arena;"
mysql -u root -p quiz_arena < database/schema.sql
mysql -u root -p quiz_arena < database/sample_data.sql
```

`schema.sql` also contains a `CREATE DATABASE IF NOT EXISTS` statement, so running
it directly (`mysql -u root -p < database/schema.sql`) works too.

This creates 4 tables (`players`, `questions`, `quiz_results`, `player_answers`)
and loads 32 sample questions across 8 categories (Java, Python, SQL, HTML, CSS,
JavaScript, Data Structures, Artificial Intelligence) and 3 difficulties.

## 2. Configure Database Credentials

Open `src/main/resources/application.properties` and update:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/quiz_arena?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=root
```

Change `username` and `password` to match your MySQL setup. If MySQL runs on a
different host/port, update the URL too.

## 3. Run the Application

```bash
mvn spring-boot:run
```

Or build a jar and run it directly:

```bash
mvn clean package
java -jar target/quiz-arena.jar
```

## 4. Play

Open your browser at:

```
http://localhost:8080
```

Landing page → Player Setup → Game Mode → Rules → Quiz → Results → Leaderboard → History.

## API Endpoints

| Method | Endpoint                              | Description                                  |
|--------|----------------------------------------|-----------------------------------------------|
| GET    | `/api/questions`                       | Get randomized questions (`category`, `difficulty`, `limit` params) |
| GET    | `/api/questions/{id}`                  | Get one question (correct answer stripped)    |
| GET    | `/api/questions/categories`            | List distinct categories                      |
| POST   | `/api/players`                         | Create a player `{name, email}`               |
| GET    | `/api/players/{id}`                    | Get a player                                  |
| GET    | `/api/players/{id}/history`            | Get a player's completed quiz history         |
| POST   | `/api/results`                         | Start a quiz session `{playerId, totalQuestions, category, difficulty}` |
| GET    | `/api/results/{resultId}`              | Get current state of a quiz session           |
| POST   | `/api/results/{resultId}/answers`      | Submit an answer `{questionId, selectedAnswer, responseTime}` |
| PUT    | `/api/results/{resultId}/finish`       | Finalize a session `{timeTaken}`              |
| GET    | `/api/leaderboard`                     | Get leaderboard (`range=today\|week\|all`, `limit`) |
| GET    | `/api/health`                          | Health check                                  |

The backend is the single source of truth for correctness and scoring — the
correct answer is never sent to the browser while a question is active, and the
frontend never calculates its own score; every point total comes from the server.

## Project Structure

```
quiz-arena/
├── pom.xml
├── README.md
├── database/
│   ├── schema.sql
│   └── sample_data.sql
└── src/main/
    ├── java/com/quizarena/
    │   ├── QuizArenaApplication.java
    │   ├── controller/   (QuestionController, PlayerController, QuizController, LeaderboardController)
    │   ├── service/      (QuestionService, PlayerService, QuizService, LeaderboardService)
    │   ├── repository/   (QuestionRepository, PlayerRepository, QuizResultRepository, PlayerAnswerRepository)
    │   ├── model/         (Question, Player, QuizResult, PlayerAnswer)
    │   ├── dto/           (request/response bodies)
    │   └── exception/    (GlobalExceptionHandler + custom exceptions)
    └── resources/
        ├── application.properties
        └── static/
            ├── index.html, player.html, mode.html, rules.html,
            │   quiz.html, results.html, leaderboard.html, history.html
            ├── css/  (common, landing, player, mode, rules, quiz, results, leaderboard, history)
            └── js/   (common, api, player, mode, rules, quiz, results, leaderboard, history)
```

## Scoring System

- **Base points**: from the question's `points` column (100 / 150 / 200 for Easy / Medium / Hard).
- **Speed bonus**: up to +50, scaled by how much of the 15s window is left when you answer.
- **Streak bonus**: `+25 × current streak` on every correct answer, computed server-side
  from the stored answer history (not trusted from the client).
- A wrong answer or a timeout resets the streak to 0 and earns 0 points.

## Bug-Prevention Notes

- **Timer**: `quiz.js` keeps a single `timerHandle` reference and always calls
  `clearInterval` before starting a new one — no overlapping timers.
- **Answer colors**: only the selected option gets highlighted on click; correct/incorrect
  colors are applied only after the server responds, and only to the selected + correct option.
- **Multiple clicks**: all four option buttons are disabled the instant one is chosen.
- **Next question**: fully resets timer, selection, and option classes before rendering
  the next question.
- **Empty results**: if no questions match the chosen category/difficulty, a
  "NO QUESTIONS AVAILABLE" screen is shown instead of a blank page.
- **Connection issues**: every page shows a "CONNECTION LOST" screen with a RETRY
  button instead of failing silently.

## Troubleshooting

- **`Communications link failure` / can't connect to MySQL** — confirm MySQL is running
  and the host/port/credentials in `application.properties` are correct.
- **`Unknown database 'quiz_arena'`** — run the `CREATE DATABASE` step above.
- **Blank question list / "NO QUESTIONS AVAILABLE"** — make sure `sample_data.sql`
  was loaded, and that your chosen category/difficulty combination actually has rows.
- **Port 8080 already in use** — change `server.port` in `application.properties`.
- **Frontend loads but API calls fail (404s in the browser console)** — make sure you're
  running the Spring Boot app (`mvn spring-boot:run`), not opening the HTML files
  directly from disk; the frontend is served by, and calls, the same Spring Boot server.

## Default Credentials to Change Before Deploying

- `spring.datasource.username` / `spring.datasource.password` in `application.properties`
  (currently `root` / `root`) — replace with a dedicated, less-privileged MySQL user.
