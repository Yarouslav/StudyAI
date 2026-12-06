# Known Limitations

- Backend працює локально.
- Для Gemini необхідне підключення до інтернету.
- Можливі обмеження квоти API.
- AI може генерувати неточні відповіді.
- Markdown відображається як звичайний текст.
- Історія запитань не зберігається.
- Авторизація користувачів відсутня.
- Рівень складності пояснення поки не обирається.
- HTTP використовується для локального тестування.
- Автоматичний фільтр персональних даних відсутній.
- URL backend поки заданий безпосередньо в Kotlin.
- Стан інтерфейсу зберігається через remember.
- Автоматизовані тести поки не реалізовано.

## Security
Не вводити реальні персональні, медичні
або фінансові дані.
Для публічного розгортання потрібен HTTPS.

## Lab 3 — Remaining limitations

- AI may not always follow the requested difficulty.
- AI-generated facts may be inaccurate.
- Prompt injection resistance is not guaranteed.
- Advanced explanations may take longer to generate.
- Markdown is displayed as plain text.
- Performance measurements use individual requests.
- Selected difficulty survives screen rotation,
  but completed answers are not persisted.
- Local history is not implemented.
- Full regression and boundary coverage is incomplete.

## Lab 4 - Known limitations

- History is stored only on the local device.
- No cloud synchronization between devices.
- No user accounts.
- New AI explanations require backend connectivity.
- Offline request queue is not implemented.
- Markdown formatting is displayed as plain text.
- Local history may be lost when application data is cleared or the application is uninstalled.
- API keys and technical backend errors are not stored in history.


## Lab 5 - Known limitations

- The last failed request is stored in ViewModel memory.
- Retry state is lost after Android process termination.
- Real AI generation requires backend availability.
- Unit tests use fake dependencies and do not verify
  real HTTP communication or Room integration.
- Automatic background retries are not implemented.
- AI responses are displayed as plain text with Markdown syntax.


## Lab 6 - AI Quiz Limitations

- Quiz generation requires an available backend and AI service.
- AI-generated questions may contain factual inaccuracies.
- Generated explanations may contain grammatical errors.
- Difficulty relevance may vary between generations.
- The quality evaluation covers only three generated quizzes.
- Automated test success does not guarantee factual AI accuracy.


## Lab 7 evaluation limitations

The final AI assessment uses a limited control dataset.
HTTP success does not guarantee factual correctness.
The AI model may generate ambiguous questions,
technical inaccuracies and language errors.

Mock testing validates application error handling,
not the actual frequency of Gemini failures.
