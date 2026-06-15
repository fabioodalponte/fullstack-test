# Agentic Java - QuizApp

RESTful Spring Boot backend for AI development quizzes. Users can browse quizzes, start attempts, submit answers, receive contextual feedback, view progress, and track mocked async email notifications.

## Tech Stack

- Java 17
- Spring Boot 3.3.5
- Spring Web
- Spring Data JPA
- H2 in-memory database
- Bean Validation
- Spring Async
- JUnit 5 and Mockito through `spring-boot-starter-test`
- Maven

## Run

```bash
mvn spring-boot:run
```

The API runs at `http://localhost:8081`. H2 console is available at `/h2-console`.

## Visible API Test Runner

With the app running, open:

```text
http://localhost:8081/api-test.html
```

This page runs visible smoke tests for the happy path, notification failure path, and correct-answer leak checks.

## Test

```bash
mvn test
```

## API Examples

List quizzes:

```bash
curl http://localhost:8081/api/quizzes
```

Get quiz details without correct answers:

```bash
curl http://localhost:8081/api/quizzes/1
```

Start an attempt:

```bash
curl -X POST http://localhost:8081/api/quizzes/1/attempts \
  -H "Content-Type: application/json" \
  -d '{"name":"Ada Lovelace","email":"ada@example.com"}'
```

Submit answers:

```bash
curl -X POST http://localhost:8081/api/attempts/1/submit \
  -H "Content-Type: application/json" \
  -d '{"answers":[{"questionId":1,"selectedOptionKey":"A"},{"questionId":2,"selectedOptionKey":"B"},{"questionId":3,"selectedOptionKey":"A"},{"questionId":4,"selectedOptionKey":"B"},{"questionId":5,"selectedOptionKey":"C"}]}'
```

View results:

```bash
curl http://localhost:8081/api/attempts/1/results
```

View user progress:

```bash
curl http://localhost:8081/api/users/1/attempts
curl http://localhost:8081/api/users/1/stats
```

View notification tracking:

```bash
curl http://localhost:8081/api/attempts/1/notification
```

Simulate notification failure by starting an attempt with an email containing `fail-notification`, for example `fail-notification@example.com`.

## Async Notification Flow

Submitting an attempt calculates the score, persists answer submissions, marks the attempt as `COMPLETED`, creates a `PENDING` notification, and triggers `NotificationService.sendAsync`. The mocked sender marks the notification as `SENT` on success or `FAILED` with an error message when the email contains `fail-notification`. Submission responses still succeed even when notification delivery fails.

## Seed Data

The app preloads two quizzes with five questions each:

- Agent Fundamentals
- RAG and LLM Applications

## Known Tradeoffs

- H2 uses an in-memory database, so data resets on restart.
- The email service is intentionally mocked.
- Authentication and authorization are out of scope for this challenge.
- Percentage scores are returned as raw doubles rather than rounded display strings.
