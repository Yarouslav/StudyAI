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
