# Functional Requirements

## Реалізовані вимоги
FR-01: Введення навчального запитання.
FR-02: Перевірка порожнього запитання.
FR-03: Обмеження введення до 2000 символів.
FR-04: Надсилання HTTP POST запиту до backend.
FR-05: Генерація пояснення через Gemini API.
FR-06: Відображення відповіді українською мовою.
FR-07: Відображення стану завантаження.
FR-08: Обробка мережевих та серверних помилок.
FR-09: Повторний запит без перезапуску.
FR-10: Відображення моделі та часу генерації.

## Нефункціональні вимоги
- Зрозумілий інтерфейс.
- Асинхронне виконання мережевих запитів.
- Захист API-ключа.
- Мінімальні дозволи Android.
- Відсутність stack trace в інтерфейсі.

## Заплановані функції
- Вибір рівня складності пояснення.
- Історія запитань.
- Генерація навчальних тестів.

## Lab 3 — Implemented requirements

- Select one of three difficulty levels.
- Use intermediate by default.
- Send difficulty to the backend.
- Validate difficulty using Pydantic.
- Adapt AI explanations to the selected level.
- Disable difficulty selection during generation.
- Preserve selected difficulty after screen rotation.
- Maintain backward compatibility.

All listed requirements passed manual testing.

## Lab 4 - Functional requirements

- FR-01: Save successful and valid AI responses locally.
- FR-02: Store ID, question, answer, difficulty, model, response time, creation date and status.
- FR-03: Display history in reverse chronological order.
- FR-04: Display an empty history message.
- FR-05: Open saved questions and answers.
- FR-06: Delete individual history records.
- FR-07: Clear history with user confirmation.
- FR-08: Preserve local records after application restart.
- FR-09: Do not save failed or incomplete AI responses.
- FR-10: Allow access to saved responses without backend connectivity.


## Lab 5 - Additional requirements

- Separate UI, domain and data responsibilities.
- Support interchangeable real and fake repositories.
- Validate questions before sending requests.
- Handle technical errors using typed results.
- Allow retrying the last failed request.
- Preserve the original question and difficulty during retry.
- Display the retry button only for retryable errors.
- Save only successful explanations to history.
- Support automated testing without external AI services.


## Lab 6 - AI Quiz Requirements

- The user can enter an educational topic.
- The user can select a difficulty level.
- The system generates five questions.
- Each question contains four answer options.
- The user can select and check an answer.
- The system displays the correct answer and explanation.
- The system calculates the final score and percentage.
- The system displays detailed answer analysis.
- Empty topics must be rejected.
- Network errors must be handled without crashing.
- Existing explanation and history functionality must remain available.

