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
