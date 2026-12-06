# System Architecture

## Компоненти
1. Android-клієнт: Kotlin, Jetpack Compose.
2. Backend: Python, FastAPI, Uvicorn.
3. AI-сервіс: Google Gemini API.

## Потік даних
Android -> HTTP POST /explain -> FastAPI
FastAPI -> Gemini API -> FastAPI
FastAPI -> JSON response -> Android

## Структура проєкту
- app/ — мобільний застосунок.
- backend/main.py — серверна логіка.
- backend/requirements.txt — залежності Python.
- backend/.env — секретні налаштування.
- backend/.gitignore — правила ігнорування файлів.
- docs/ — база знань про проєкт.

## Мережевий зв'язок
Backend: http://127.0.0.1:8000
Android Emulator: http://10.0.2.2:8000

## Асинхронність
Android використовує Kotlin Coroutines.
Мережеві операції виконуються через Dispatchers.IO.

## Збереження даних
Постійне збереження історії поки не реалізовано.

## Lab 3 — Updated architecture

Android UI (RadioButton)
    -> JSON request (question, difficulty)
    -> FastAPI POST /explain
    -> Pydantic validation
    -> Difficulty-specific prompt
    -> Gemini 2.5 Flash
    -> JSON response
    -> Android UI

No new dependencies or database components were added.

## Lab 4 - Local storage architecture

The Android application includes a local Room database.

Components:
- HistoryEntity: database table structure.
- HistoryDao: insert, read and delete operations.
- StudyDatabase: Room database configuration.
- HistoryRepository: data access abstraction.
- HistoryScreen: history list and detailed view.
- MainActivity: integration of AI responses with local storage.

Data flow:
MainActivity -> HistoryRepository -> HistoryDao -> Room / SQLite.

The backend and Gemini API remain unchanged.


## Lab 5 - Refactored architecture

Before refactoring, MainActivity contained:
- UI rendering and state management.
- HTTP requests and JSON parsing.
- Input validation and error handling.
- History storage logic.

After refactoring:

    MainActivity / StudyAIScreen
        -> StudyViewModel
        -> ExplainUseCase
        -> ExplanationRepository
            -> RealExplanationRepository
                -> ExplanationRemoteDataSource
                    -> FastAPI / Gemini
            -> FakeExplanationRepository

StudyViewModel also receives a history-saving operation
through its constructor.

AppContainer provides dependencies using constructor injection.

StudyUiState represents the current screen state.

The existing Room database and HistoryScreen are preserved.


## Lab 6 - Quiz Architecture

The AI Quiz feature follows the existing layered architecture
and MVVM principles introduced in Lab 5.

Data flow:

Quiz UI -> ViewModel -> Use Cases -> Repository -> Remote Data Source
-> FastAPI POST /quiz -> Gemini API

Responsibilities:
- Presentation: quiz interface and UI state.
- Domain: quiz models, validation and score calculation.
- Data: HTTP requests and response processing.
- Backend: prompt construction and AI quiz generation.

The existing explanation and local history features are preserved.


## Lab 7 — Duplicate request protection

StudyViewModel uses an atomic compareAndSet transition
to prevent overlapping requests.

A 1000 ms rapid-click protection interval was added.
Existing loading-state and retry behavior are retained.
