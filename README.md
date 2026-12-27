```text
                /##|                     /# /#
______________  |##|                    /  /
\############/  |##|              __      __
 ----------##|  |##|___          /##|    |##\
           ##|  |#######\        |##/     \##|
           ##|  |##| \###\      /##/       \##\
           ##|  |##|   \#/     /##/         \##\
___________##|  |##|          /##/           \##|
\############|  |##|        _/##/             \#/
 ------------   \#/        /__/
```

Kotoba is a Spring Boot REST API for Japanese vocabulary practice. Search by Japanese word, kana reading or English meaning, then generate a multiple-choice quiz and review missed words with example sentences.

[API reference](docs/API_REFERENCE.md) · [Getting started](#getting-started) · [Quiz example](#generate-a-quiz)

## Features

- Browse 50 vocabulary entries split evenly between JLPT N5 and N4.
- Combine level, word category and keyword filters. Sort results by ID, reading or English meaning.
- Pick a random word or inspect vocabulary counts by level and category.
- Practice word-to-meaning, meaning-to-word or word-to-reading questions in sets of 5, 10 or 15.
- Submit once per quiz and review the score, selected answers, corrections and examples.

## Tech stack

| Component | Technology |
| --- | --- |
| Language and build | Java 25, Maven Wrapper |
| Web API | Spring Boot 4.2.1, Spring MVC, JSON |
| Storage | Java collections and concurrent maps |
| Logging | SLF4J and Logback |
| Testing | Spring Boot Test and REST Client request files |

## Architecture

- **Controllers** — `VocabularyController` and `QuizController` receive HTTP requests and return JSON responses.
- **Services** — `VocabularyService` filters and sorts words. `QuizService` generates questions, validates submissions and grades answers.
- **Repositories** — `VocabularyRepository` reads the bundled vocabulary. `QuizRepository` and `QuizResultRepository` store quizzes and results in memory.
- **Request and response DTOs** — Java records define the data exchanged with clients. The quiz response omits the answer key.
- **Exception handling** — `GlobalExceptionHandler` converts exceptions into HTTP status codes and JSON error messages.

## Project structure

| Location | Contents |
| --- | --- |
| [Application source](src/main/java/com/tofudev/kotoba_api/) | Entry point, controllers, services, repositories, models, DTOs and exception handlers |
| [Vocabulary data](src/main/java/com/tofudev/kotoba_api/data/VocabularyData.java) | Japanese words, readings, English meanings and examples |
| [Configuration](src/main/resources/application.properties) | Application name and logging settings |
| [Tests](src/test/java/) | Spring application context test |
| [Requests](requests/) | HTTP examples for manual checks |
| [API reference](docs/API_REFERENCE.md) | Parameters, response bodies and error cases |

## Getting started

Install JDK 25 and Git. The included Maven Wrapper downloads build dependencies on the first run. The application loads its own vocabulary at startup and requires no database.

```bash
git clone https://github.com/Shiroik1/kotoba-api.git
cd kotoba-api
java -version
./mvnw spring-boot:run
```

On Windows PowerShell, run `./mvnw.cmd spring-boot:run`. Leave the application running and open a second terminal. The default base URL is `http://localhost:8080/api`.

```bash
curl http://localhost:8080/api/vocabulary/count
```

The bundled dataset returns `50`.

## API endpoints

| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/api/vocabulary` | List, filter and sort entries |
| GET | `/api/vocabulary/{id}` | Look up one entry |
| GET | `/api/vocabulary/count` | Count all entries |
| GET | `/api/vocabulary/random` | Pick one entry |
| GET | `/api/vocabulary/search` | Search with a required keyword |
| GET | `/api/vocabulary/statistics` | Count by level and category |
| GET | `/api/vocabulary/statistics/breakdown` | Count categories within each populated level |
| POST | `/api/quizzes` | Generate a quiz |
| POST | `/api/quizzes/{quizId}/submit` | Submit answers and receive a score |
| GET | `/api/quizzes/{quizId}/result` | Retrieve the saved result |

## Examples

### Find an N5 verb

```bash
curl 'http://localhost:8080/api/vocabulary?level=N5&category=VERB&keyword=read'
```

**200 OK**

```json
[
  {
    "id": 17,
    "word": "読む",
    "reading": "よむ",
    "meaning": "To read",
    "level": "N5",
    "category": "VERB",
    "example": {
      "japanese": "寝る前に本を読みます。",
      "english": "I read a book before sleeping."
    }
  }
]
```

### Generate a quiz

```bash
curl -X POST http://localhost:8080/api/quizzes -H 'Content-Type: application/json' -d '{"level":"N5","size":5,"type":"WORD_TO_MEANING"}'
```

A successful request returns `201 Created` with a new `quizId` and five questions. Keep this ID and select one exact choice per question. The [complete quiz example](docs/API_REFERENCE.md#quiz-workflow) follows the same ID through generation, submission and review.

## Quiz rules

Each question has four shuffled choices. Kotoba prioritizes alternatives from the same category and fills remaining slots from the requested level. The pass mark is **80%**. A five-question quiz requires four correct answers.

A quiz and its result share a **30-minute window from creation**. Invalid submissions can be corrected. A second successful submission is blocked with `409 Conflict`.

## Error handling

The API returns JSON errors with a timestamp, HTTP status, error name, message and request path. For example, requesting `/api/vocabulary/999` returns `404 Not Found`.

```json
{
  "timestamp": "2026-12-27T22:20:53.171719",
  "status": 404,
  "error": "Not Found",
  "message": "Vocabulary with ID 999 was not found.",
  "path": "/api/vocabulary/999"
}
```

## Testing

Run the build and the included application context test from the repository root.

```bash
./mvnw clean verify
```

For manual checks, start the application and open [vocabulary.http](requests/vocabulary.http), [filtering.http](requests/filtering.http) or [sorting.http](requests/sorting.http) in VS Code with REST Client. For quizzes, use the generated choices from your current session. Application logs are written to `logs/kotoba-api.log`.

## Current limitations

- This learning project has no authentication. Use it locally and keep quiz IDs private.
- Restarting the application clears quizzes and scores. Separate server instances do not share sessions.
- The dataset contains N5 and N4 entries only. N3, N2 and N1 filters return empty lists.
- Scores currently round to whole percentages. Some unsupported enum values return HTTP 500. See [error responses](docs/API_REFERENCE.md#error-responses).

## Possible improvements

Add more vocabulary levels, persist quiz history across restarts and automate endpoint regression tests.
