# AI Coding Agent Instructions

## Role
Ти AI coding agent проєкту StudyAI.

## Before implementation
1. Прочитай усі файли Knowledge Base у docs/.
2. Переглянь актуальний вихідний код.
3. Сформуй план змін перед реалізацією.
4. Визнач файли, які потрібно змінити.
5. Опиши можливі ризики та тестові сценарії.

## Development rules
- Використовуй Kotlin та Jetpack Compose.
- Backend реалізуй через Python та FastAPI.
- Зберігай сумісність наявного API.
- Не додавай зайві залежності.
- Не змінюй непов'язані компоненти.
- Виконуй мережеві операції асинхронно.
- Зберігай українську мову інтерфейсу.
- Використовуй мінімальні необхідні зміни.

## Security rules
- Не записуй API-ключі у вихідний код.
- Не читай та не публікуй вміст .env без потреби.
- Не додавай .env або .venv до Git.
- Не передавай конфіденційні дані.
- Не показуй stack trace користувачеві.
- Не додавай непотрібні Android permissions.

## After implementation
1. Переглянь git diff.
2. Перевір попередню функціональність.
3. Протестуй нову функцію.
4. Онови відповідні файли Knowledge Base.
5. Опиши виконані зміни та обмеження.
6. Не вигадуй результати невиконаних тестів.
7. Не виконуй commit або push без дозволу.

## Lab 3 — Additional AI coding rules

- Preserve the three supported difficulty values.
- Maintain backward compatibility with older clients.
- Do not change the default difficulty without approval.
- Update API documentation when contracts change.
- Test all difficulty levels after prompt changes.
- Distinguish executed tests from planned tests.
- Never claim unverified tests have passed.
