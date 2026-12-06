# AI Component

## Провайдер
Google Gemini API.

## Модель
gemini-2.5-flash

## SDK
google-genai==3.7.0

## Конфігурація
GEMINI_API_KEY та GEMINI_MODEL зчитуються з .env.
API-ключ не передається Android-клієнту.

## Структура AI-відповіді
1. Коротке визначення.
2. Пояснення простими словами.
3. Практичний приклад.
4. Короткий висновок.

## Вимоги
- Відповідати українською мовою.
- Не вигадувати неперевірені факти.
- Перевіряти наявність відповіді AI.
- Вимірювати час обробки через time.perf_counter().
- Обробляти помилки без розкриття секретів.

## Виклик моделі
client.models.generate_content()

## Обмеження
AI може генерувати неточну інформацію.
Робота залежить від інтернету та квоти API.

## Lab 3 — Adaptive AI explanations

DIFFICULTY_INSTRUCTIONS maps validated difficulty
values to predefined prompt instructions.

Beginner: simple language and everyday analogies.
Intermediate: terminology and practical examples.
Advanced: technical mechanisms and detailed examples.

The Gemini model remains gemini-2.5-flash.
No additional model training is required.

## Lab 6 - AI Quiz Component

The Gemini AI model generates structured educational quizzes
based on a user-selected topic and difficulty level.

The generated content includes:
- Five educational questions.
- Four answer options per question.
- Correct answer index.
- Educational explanation.

The backend processes the generated response and returns
structured JSON to the mobile application.

The mobile application evaluates selected answers and
calculates the final result.

Manual AI quality evaluation is documented in:
docs/ai-quiz-evaluation.md

