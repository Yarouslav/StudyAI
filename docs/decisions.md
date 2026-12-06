# Architecture Decisions

## ADR-001: Kotlin and Jetpack Compose
Рішення: нативний Android-застосунок.
Причина: декларативний інтерфейс та підтримка Android.

## ADR-002: FastAPI
Рішення: Python backend.
Причина: REST API, Pydantic та Swagger UI.

## ADR-003: Gemini API
Рішення: зовнішня генеративна AI-модель.
Причина: генерація навчальних пояснень.

## ADR-004: Server-side API key
Рішення: зберігати ключ у backend/.env.
Причина: не розкривати ключ Android-клієнту.

## ADR-005: HttpURLConnection
Рішення: використовувати стандартний HTTP-клієнт.
Причина: простота та відсутність додаткових залежностей.

## ADR-006: Kotlin Coroutines
Рішення: виконувати мережеві операції в Dispatchers.IO.
Причина: не блокувати інтерфейс.

## ADR-007: Local development
Рішення: локальний сервер та Android Emulator.
Причина: спрощення розробки та тестування.

## ADR-008: Error handling
Рішення: контрольовані HTTP-помилки та повідомлення UI.
Причина: стабільність і захист внутрішніх деталей.

## Lab 3 — Technical decisions

- Use RadioButton for simple difficulty selection.
- Use rememberSaveable to preserve selected difficulty.
- Use Literal for backend validation.
- Use intermediate as the default for compatibility.
- Return HTTP 422 for invalid difficulty.
- Preserve the existing API response structure.
- Use predefined prompts instead of model training.
- Avoid new external dependencies.
- Disable difficulty selection during generation.

## Decision: prevent duplicate requests

Problem: duplicate requests during rapid user interaction.

Decision: atomic loading-state transition and
a 1000 ms rapid-click protection interval.

Reason: improve request consistency and avoid
unnecessary AI API calls.

Retest: PASS.
