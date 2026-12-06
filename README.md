# StudyAI

StudyAI — мобільний AI-помічник для навчання, який генерує пояснення навчальних тем українською мовою.

## Технології

- Kotlin
- Jetpack Compose
- Python 3.12
- FastAPI
- Google Gemini 2.5 Flash
- REST API
- JSON

## Запуск backend

```powershell
cd backend
python -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
```

Створити файл `.env` у папці backend:

```env
GEMINI_API_KEY=YOUR_API_KEY
GEMINI_MODEL=gemini-2.5-flash
```

Запустити сервер:

```powershell
.\.venv\Scripts\python.exe -m uvicorn main:app --reload --host 127.0.0.1 --port 8000
```

Swagger UI: http://127.0.0.1:8000/docs

## Запуск Android-додатка

Відкрити проєкт в Android Studio, запустити емулятор та натиснути Run.

Адреса backend для емулятора: http://10.0.2.2:8000

## API endpoints

- GET / — інформація про сервер.
- GET /health — перевірка доступності.
- POST /explain — генерація навчального пояснення.

Приклад запиту:

```json
{
  "question": "What is Docker?"
}
```

Приклад формату відповіді:

```json
{
  "question": "What is Docker?",
  "answer": "Docker — це платформа контейнеризації...",
  "model": "gemini-2.5-flash",
  "response_time": 3.09
}
```

## Результати тестування

| Запитання | Час генерації |
|---|---:|
| Kubernetes | 2.87 с |
| Docker | 3.09 с |
| REST API | 2.39 с |
| TCP/IP | 2.70 с |
| SQL | 2.79 с |

Середній час генерації: 2.77 с.

Перевірено коректні та порожні запити, недоступність сервера, помилки AI, некоректний JSON та повторні запити.

## Обмеження

- Необхідне підключення до інтернету для роботи Gemini.
- Можливі обмеження квоти Gemini API.
- AI може генерувати неточні відповіді.
- Backend працює локально.
- Форматування Markdown поки не підтримується.
- HTTP використовується лише для локального тестування.

## Автор

Процюк Ярослав, група ІК-41.
## Laboratory 3 — Vibe Coding and Knowledge Base

StudyAI supports three explanation difficulty levels:

- Beginner
- Intermediate (default)
- Advanced

The feature uses Kotlin, Jetpack Compose,
FastAPI, Pydantic and Gemini 2.5 Flash.

Project documentation is available in the docs directory.
AI planning experiments are stored in docs/experiments.

### Testing results

- Backend: 5/5 passed.
- Android: 7/7 passed.
- Additional regression tests: 3/3 passed.
- Total: 15/15 executed tests passed.

## Lab 4 - Local data storage

StudyAI uses Room (SQLite) to store successful AI responses locally.

Features:
- Automatic saving of successful AI responses.
- History sorted from newest to oldest.
- Detailed view of saved questions and answers.
- Access to history without a backend connection.
- Deletion of individual records.
- Clearing history with confirmation.
- Persistent storage after application restart.


## Laboratory work 5 - Architecture refactoring

Variant A: Mobile client refactoring.

Selected scenario: AI explanation generation.

Implemented:
- MVVM architecture.
- Separation of UI, domain and data layers.
- Constructor Dependency Injection.
- Real and Fake ExplanationRepository.
- Controlled error handling.
- Retry of the last failed request.
- Local history storage using Room.
- 15 successful automated tests.

### Build and testing

    .\gradlew.bat :app:assembleDebug
    .\gradlew.bat :app:testDebugUnitTest

Unit tests do not require a running backend or Gemini API.


## Lab 6 - AI Quiz Generation

Implemented a new AI-powered quiz feature.

Features:
- Quiz generation by educational topic.
- Three difficulty levels.
- Five questions with four answer options.
- Immediate answer validation and explanations.
- Final score and percentage calculation.
- Detailed answer analysis.
- Input validation and network error handling.

API endpoint: POST /quiz

Testing results:
- 31 automated tests passed.
- 0 failures.
- AI quality evaluation: 97.14%.
- Average generation time: 3.11 seconds.


## Final version — Laboratory 7

StudyAI supports:
- AI educational explanations
- Three difficulty levels
- Local request history
- Error handling and retry
- AI quiz generation
- Quiz score calculation
- Protection against rapid repeated requests

### Backend setup

Open a terminal in the backend directory.

    python -m venv .venv
    .\.venv\Scripts\Activate.ps1
    pip install -r requirements.txt

Create a .env file using .env.example and configure
your Gemini API key.

Start the backend:

    python -m uvicorn main:app --host 0.0.0.0 --port 8000

Health check:

    http://127.0.0.1:8000/health

Swagger documentation:

    http://127.0.0.1:8000/docs

Android emulator backend address:

    http://10.0.2.2:8000

### Android setup

Open the project in Android Studio.
Synchronize Gradle and start an Android emulator.

Build the APK:

    .\gradlew.bat assembleDebug

Run automated tests:

    .\gradlew.bat testDebugUnitTest

APK location:

    app/build/outputs/apk/debug/app-debug.apk

### Final validation

- Functional tests: 10/10
- Automated tests: 31/31
- API checks: 15/15
- Fixed defects: 1
- Manual AI quiz quality assessment: 95%

See [Final validation](docs/lab7-final-validation.md)
for testing details and limitations.
