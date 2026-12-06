# API Contract

## GET /
Response 200:
{"message": "StudyAI Backend is running"}

## GET /health
Response 200:
{"status": "ok"}

## POST /explain
Content-Type: application/json

Request:
{
  "question": "What is Docker?"
}

## Validation
question: string, від 1 до 2000 символів.
Порожні запитання відхиляються.
Пробіли на початку та в кінці видаляються.

## Response 200
{
  "question": "What is Docker?",
  "answer": "Навчальне пояснення...",
  "model": "gemini-2.5-flash",
  "response_time": 3.09
}

## Error codes
- 422 — некоректні вхідні дані.
- 502 — помилка AI або порожня відповідь AI.
- 503 — AI-сервіс не налаштований.

## Android timeouts
- Connection timeout: 10000 ms.
- Read timeout: 60000 ms.

## Compatibility
Не змінювати існуючий контракт без необхідності.
Нові параметри повинні мати значення за замовчуванням.

## Lab 3 — API contract v1.1.0

POST /explain

Request example:

{
  "question": "What is Docker?",
  "difficulty": "beginner"
}

Allowed difficulty values:
- beginner
- intermediate
- advanced

The difficulty field is optional.
Default: intermediate.

Response fields remain unchanged:
- question
- answer
- model
- response_time

HTTP status codes:
- 200: Success
- 422: Validation error
- 502: AI service error
- 503: AI service configuration unavailable

Invalid difficulty returns HTTP 422, not HTTP 400.

## POST /quiz

Generates an educational quiz using Gemini AI.

Request:
{
  "topic": "Docker",
  "difficulty": "intermediate"
}

Supported difficulty levels:
- beginner
- intermediate
- advanced

Response fields:
- topic
- difficulty
- questions
- model
- response_time

Each question contains:
- question
- options
- correct_index
- explanation

The quiz contains five questions with four options each.
The correct_index field uses zero-based indexing (0-3).

HTTP status codes:
- 200: Successful generation.
- 422: Invalid request data.

