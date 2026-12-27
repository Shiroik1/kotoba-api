# Kotoba API reference

[Project README](../README.md) · [Vocabulary](#vocabulary) · [Quiz workflow](#quiz-workflow) · [Error responses](#error-responses)

Use `http://localhost:8080/api` as the base URL. Paths below are relative to this URL. Send JSON request bodies with `Content-Type: application/json`. No authentication is required.

## Vocabulary

### List and filter words

`GET /vocabulary` · **200 OK**

All query parameters are optional. Filters apply together before sorting. Omit unused parameters. A blank value fails validation. The response is an array, including `[]` when nothing matches.

| Parameter | Accepted values | Default |
| --- | --- | --- |
| `level` | `N5`, `N4`, `N3`, `N2`, `N1` | All levels |
| `category` | `NOUN`, `VERB`, `I_ADJECTIVE`, `NA_ADJECTIVE`, `ADVERB`, `EXPRESSION` | All categories |
| `keyword` | 1–50 characters after trimming. Matches part of a word, reading or English meaning | No keyword filter |
| `sortBy` | `ID`, `READING`, `MEANING` | `ID` |
| `order` | `ASC`, `DESC` | `ASC` |

Enum values and English keyword matching are case-insensitive. Category names also accept hyphens, such as `i-adjective`. Reading uses Java string order. Meaning ignores case and uses ID to break ties.

```http
GET /api/vocabulary?level=N5&category=VERB&keyword=read&sortBy=reading&order=asc
```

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

### Look up a word

`GET /vocabulary/{id}` · **200 OK**

Supply a positive integer in the Java `long` range. Invalid IDs return 400. A valid ID with no matching entry returns 404. Example request path — `/api/vocabulary/1`.

```json
{
  "id": 1,
  "word": "学校",
  "reading": "がっこう",
  "meaning": "School",
  "level": "N5",
  "category": "NOUN",
  "example": {
    "japanese": "毎日学校へ行きます。",
    "english": "I go to school everyday."
  }
}
```

The same vocabulary object appears in list, search and random responses. The nested `example` pairs the Japanese sentence with its English translation.

### Count entries

`GET /vocabulary/count` · **200 OK**

Returns the size of the entire dataset as a JSON number.

```json
50
```

### Get a random word

`GET /vocabulary/random` · **200 OK**

Each request selects one entry from the entire dataset. Repeated calls may return the same word.

```json
{
  "id": 39,
  "word": "決める",
  "reading": "きめる",
  "meaning": "To decide",
  "level": "N4",
  "category": "VERB",
  "example": {
    "japanese": "旅行の日を決めました。",
    "english": "I decided on the date of the trip."
  }
}
```

### Search by keyword

`GET /vocabulary/search?keyword=teach` · **200 OK**

This route requires a nonblank `keyword` of up to 50 characters after trimming. Missing, blank or oversized keywords return 400. Use the list route to combine a keyword with other filters.

```json
[
  {
    "id": 2,
    "word": "先生",
    "reading": "せんせい",
    "meaning": "Teacher",
    "level": "N5",
    "category": "NOUN",
    "example": {
      "japanese": "ミラさんは先生です。",
      "english": "Miller is a teacher."
    }
  }
]
```

### Get overall statistics

`GET /vocabulary/statistics` · **200 OK**

The level and category totals each count the same vocabulary entries. Empty levels appear with zero counts.

```json
{
  "total": 50,
  "byLevel": {
    "N5": 25,
    "N4": 25,
    "N3": 0,
    "N2": 0,
    "N1": 0
  },
  "byCategory": {
    "NOUN": 18,
    "VERB": 12,
    "I_ADJECTIVE": 7,
    "NA_ADJECTIVE": 6,
    "ADVERB": 4,
    "EXPRESSION": 3
  }
}
```

### Get category counts by level

`GET /vocabulary/statistics/breakdown` · **200 OK**

The outer keys are populated levels. Each inner object maps categories to counts. Treat absent levels as empty when rendering a chart.

```json
{
  "N5": {
    "NOUN": 9,
    "VERB": 6,
    "I_ADJECTIVE": 4,
    "NA_ADJECTIVE": 2,
    "ADVERB": 2,
    "EXPRESSION": 2
  },
  "N4": {
    "NOUN": 9,
    "VERB": 6,
    "I_ADJECTIVE": 3,
    "NA_ADJECTIVE": 4,
    "ADVERB": 2,
    "EXPRESSION": 1
  }
}
```

## Quiz workflow

These three requests follow one quiz. When testing locally, replace the sample UUID and answers with values from your own generation response. The ID expires 30 minutes after creation, even if you submit just before the deadline.

### 1. Generate a quiz

`POST /quizzes` · **201 Created**

| Required field | JSON type | Accepted values |
| --- | --- | --- |
| `level` | String | A JLPT level. Only N5 and N4 have enough entries in the bundled dataset |
| `size` | Integer | 5, 10 or 15 |
| `type` | String | One of the modes below |

| Mode | Prompt | Choose |
| --- | --- | --- |
| `WORD_TO_MEANING` | 学校 | School |
| `WORD_TO_READING` | 学校 | がっこう |
| `MEANING_TO_WORD` | School | 学校 |

**Request body**

```json
{
  "level": "N5",
  "size": 5,
  "type": "WORD_TO_MEANING"
}
```

**Response**

```json
{
  "quizId": "8bedc92f-0ae0-4a1b-b6fb-2edfe237e771",
  "level": "N5",
  "type": "WORD_TO_MEANING",
  "totalQuestions": 5,
  "questions": [
    {
      "questionNumber": 1,
      "question": "とても",
      "choices": [
        "Always",
        "To drink",
        "To go",
        "Very"
      ]
    },
    {
      "questionNumber": 2,
      "question": "旅行",
      "choices": [
        "Water",
        "Travel",
        "Student",
        "Teacher"
      ]
    },
    {
      "questionNumber": 3,
      "question": "元気",
      "choices": [
        "School",
        "Quiet",
        "Always",
        "Energetic"
      ]
    },
    {
      "questionNumber": 4,
      "question": "安い",
      "choices": [
        "Big",
        "Cheap",
        "Small",
        "Expensive"
      ]
    },
    {
      "questionNumber": 5,
      "question": "静か",
      "choices": [
        "Quiet",
        "Small",
        "Cheap",
        "Energetic"
      ]
    }
  ]
}
```

Each question has a one-based number and four choices. The generation response omits the answer key and vocabulary IDs. Insufficient vocabulary or too few distinct distractors returns 422.

### 2. Submit answers

`POST /quizzes/{quizId}/submit` · **200 OK**

Use the UUID from step 1. Send each question number exactly once, in any order. Copy the selected choice text exactly, including case. The API accepts an incorrect choice for grading. Text outside the choices fails validation.

```http
POST /api/quizzes/8bedc92f-0ae0-4a1b-b6fb-2edfe237e771/submit
Content-Type: application/json
```

**Request body**

```json
{
  "answers": [
    {
      "questionNumber": 1,
      "answer": "Very"
    },
    {
      "questionNumber": 2,
      "answer": "Travel"
    },
    {
      "questionNumber": 3,
      "answer": "Energetic"
    },
    {
      "questionNumber": 4,
      "answer": "Cheap"
    },
    {
      "questionNumber": 5,
      "answer": "Small"
    }
  ]
}
```

**Response**

```json
{
  "quizId": "8bedc92f-0ae0-4a1b-b6fb-2edfe237e771",
  "level": "N5",
  "type": "WORD_TO_MEANING",
  "totalQuestions": 5,
  "correctAnswers": 4,
  "incorrectAnswers": 1,
  "percentage": 80.0,
  "passed": true,
  "mistakes": [
    {
      "questionNumber": 5,
      "question": "静か",
      "selectedAnswer": "Small",
      "correctAnswer": "Quiet",
      "reading": "しずか",
      "meaning": "Quiet",
      "example": {
        "japanese": "ここは静かな町です。",
        "english": "This is a quiet town."
      }
    }
  ],
  "submittedAt": "2026-12-27T22:20:53.168027"
}
```

The fifth answer was an available choice, so it counted as a mistake. Four of five correct answers meet the 80% pass mark. A perfect result has an empty `mistakes` array. The API currently rounds percentages to whole numbers, so 11/15 returns `73.0`.

Missing answers, duplicate numbers and invalid choices return 400. A rejected attempt can be corrected. The first successful submission stores the result. A repeat submission returns 409.

### 3. Retrieve the result

`GET /quizzes/{quizId}/result` · **200 OK**

```http
GET /api/quizzes/8bedc92f-0ae0-4a1b-b6fb-2edfe237e771/result
```

The response is the complete result object from step 2, including the original `submittedAt` and mistakes. Reading the result does not regrade the quiz or extend the session. Timestamps are server-local values without a UTC offset.

| Quiz state | Result lookup |
| --- | --- |
| Active, awaiting submission | 409 Conflict |
| Submitted and still active | 200 OK |
| Expired and still stored | 410 Gone |
| Unknown, removed or lost after restart | 404 Not Found |

## Error responses

For a missing entry, `GET /api/vocabulary/999` returns **404 Not Found**.

```json
{
  "timestamp": "2026-12-27T22:20:53.171719",
  "status": 404,
  "error": "Not Found",
  "message": "Vocabulary with ID 999 was not found.",
  "path": "/api/vocabulary/999"
}
```

Use the HTTP status to decide how to handle a failure. The message describes the specific request.

| Status | Example | Client action |
| --- | --- | --- |
| 400 Bad Request | Invalid UUID, malformed JSON, unsupported quiz size or incomplete answers | Correct the input before retrying |
| 404 Not Found | Unknown word or quiz ID | Check the ID or start a new quiz |
| 405 Method Not Allowed | GET on the quiz generation route | Use the documented HTTP method |
| 409 Conflict | Duplicate submission or premature result lookup | Retrieve the existing result or submit first |
| 410 Gone | Expired quiz still in memory | Generate a new quiz |
| 415 Unsupported Media Type | Plain text sent to a JSON endpoint | Send JSON and set the content type |
| 422 Unprocessable Content | Quiz requested for N1 with no N1 entries | Select a populated level |
| 500 Internal Server Error | Unexpected failure, including some invalid enum inputs | Check supported values before retrying |

**Known validation issue.** The current build returns 500 for `GET /api/vocabulary?level=N6` and for quiz type `BAD`. Use the listed enum values. A valid but empty level such as N1 returns an empty list for vocabulary queries and 422 for quiz generation.
