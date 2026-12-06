# Testing

## Функціональні тести лабораторної 2

| ID | Сценарій | Очікуваний результат | Статус |
|---|---|---|---|
| T01 | Коректне запитання | Відповідь AI | Passed |
| T02 | Порожнє запитання | Повідомлення про помилку | Passed |
| T03 | Backend вимкнено | Помилка підключення | Passed |
| T04 | Помилка Gemini | Контрольована помилка | Passed |
| T05 | Некоректний JSON-запит | HTTP 422 | Passed |
| T06 | Повторний запит | Нова відповідь | Passed |
| T07 | Некоректна JSON-відповідь | Повідомлення про помилку | Passed |

## AI Testing

| Запитання | Час, с |
|---|---:|
| Kubernetes | 2.87 |
| Docker | 3.09 |
| REST API | 2.39 |
| TCP/IP | 2.70 |
| SQL | 2.79 |

Середній час: 2.77 с.

## Середовище
Android Emulator Pixel 6 API 35.
Swagger UI.
Локальний FastAPI backend.

## Regression Testing
Після кожної зміни перевіряти попередні сценарії.
Нові функції повинні мати окремі тестові сценарії.

## Laboratory 3 — Difficulty Selection Testing

### Backend tests

| ID | Scenario | HTTP | Time, s | Status |
|---|---|---|---|---|
| T08 | Beginner | 200 | 3.11 | Passed |
| T09 | Intermediate | 200 | 3.80 | Passed |
| T10 | Advanced | 200 | 5.02 | Passed |
| T11 | Missing difficulty | 200 | 3.93 | Passed |
| T12 | Invalid difficulty: expert | 422 | - | Passed |

### Android integration tests

| ID | Scenario | Status |
|---|---|---|
| UI-01 | Beginner explanation | Passed |
| UI-02 | Intermediate explanation | Passed |
| UI-03 | Advanced explanation | Passed |
| UI-04 | Empty question | Passed |
| UI-05 | Difficulty locked during generation | Passed |
| UI-06 | Difficulty saved after screen rotation | Passed |
| UI-07 | Backend unavailable | Passed |

### Results

Backend: 5/5 passed.
Android: 7/7 passed.
Total: 12/12 executed tests passed.

Average generation time for three difficulty levels:
3.98 seconds.

Advanced explanation generation: 5.02 seconds.

### Remaining limitations

Other planned regression and boundary tests are Not Run.
AI response accuracy is not guaranteed.
Markdown formatting is displayed as plain text.
Performance results are based on individual requests.

## Lab 3 — Additional regression tests

| ID | Scenario | HTTP | Status |
|---|---|---|---|
| T13 | GET /health | 200 | Passed |
| T14 | Empty question | 422 | Passed |
| T15 | Whitespace-only question | 422 | Passed |

Final Lab 3 results:
- Backend difficulty tests: 5/5.
- Android integration tests: 7/7.
- Additional regression tests: 3/3.
- Total: 15/15 executed tests passed.

Other planned scenarios remain Not Run.

## Lab 4 - Manual testing

| Test | Expected result | Actual result | Status |
|---|---|---|---|
| Empty history | Empty state message | Empty state displayed | PASS |
| Docker request | Record saved | Record displayed | PASS |
| TCP/IP request | Record saved | Record displayed | PASS |
| History ordering | Newest record first | Newest record displayed first | PASS |
| Record details | Saved answer displayed | Answer and metadata displayed | PASS |
| Backend unavailable | History remains accessible | History accessible | PASS |
| Failed SQL request | Error displayed | Connection error displayed | PASS |
| Failed request storage | No new record | History unchanged | PASS |
| Delete record | Record removed | Confirmed by manual testing | PASS |
| Clear confirmation | Confirmation dialog displayed | Dialog displayed | PASS |
| Cancel clearing | Records remain | Records remain unchanged | PASS |
| Clear all records | Empty history | Empty history displayed | PASS |
| Restart after deletion | Deleted records remain absent | Confirmed by manual testing | PASS |



## Lab 5 - Testing results

### Automated testing

- ExplainUseCaseTest: 10 passed.
- StudyViewModelTest: 4 passed.
- ExampleUnitTest: 1 passed.

Total: 15 tests.
Failures: 0.
Ignored: 0.
Success rate: 100%.
Duration: 0.158 seconds.

### Manual regression testing

- Successful AI explanation: PASS.
- Advanced difficulty: PASS.
- Empty question validation: PASS.
- History storage: PASS.
- History display: PASS.
- History clearing confirmation: PASS.
- History clearing: PASS.
- Backend unavailable: PASS.
- Generation after screen rotation: PASS (user observation).

### Retry testing

- Retry button after network failure: PASS.
- Repeated failure: PASS.
- Retry after backend restart: PASS.
- Original question preserved: PASS.
- Original difficulty preserved: PASS.
- Successful response saved once: PASS.
- Retry button hidden after success: PASS.
- Retry unavailable for empty input: PASS.


## Lab 5 - Testing results

### Automated testing

- ExplainUseCaseTest: 10 passed.
- StudyViewModelTest: 4 passed.
- ExampleUnitTest: 1 passed.

Total: 15 tests.
Failures: 0.
Ignored: 0.
Success rate: 100%.
Duration: 0.158 seconds.

### Manual regression testing

- Successful AI explanation: PASS.
- Advanced difficulty: PASS.
- Empty question validation: PASS.
- History storage: PASS.
- History display: PASS.
- History clearing confirmation: PASS.
- History clearing: PASS.
- Backend unavailable: PASS.
- Generation after screen rotation: PASS (user observation).

### Retry testing

- Retry button after network failure: PASS.
- Repeated failure: PASS.
- Retry after backend restart: PASS.
- Original question preserved: PASS.
- Original difficulty preserved: PASS.
- Successful response saved once: PASS.
- Retry button hidden after success: PASS.
- Retry unavailable for empty input: PASS.


## Lab 6 - Testing Results

### Automated tests

Total tests: 31
Passed: 31
Failed: 0
Ignored: 0
Success rate: 100%
Execution time: 0.201 seconds

Package distribution:
- com.example.studyai: 1 test
- com.example.studyai.domain.usecase: 26 tests
- com.example.studyai.presentation: 4 tests

### Manual API tests

| Scenario | Expected | Actual | Status |
|---|---|---|---|
| Python beginner | HTTP 200 | HTTP 200 | PASS |
| Docker intermediate | HTTP 200 | HTTP 200 | PASS |
| TCP/IP advanced | HTTP 200 | HTTP 200 | PASS |
| Empty topic | HTTP 422 | HTTP 422 | PASS |
| Whitespace topic | HTTP 422 | HTTP 422 | PASS |
| Invalid difficulty | HTTP 422 | HTTP 422 | PASS |

### Manual mobile tests

| Scenario | Status |
|---|---|
| Open AI Quiz screen | PASS |
| Generate five questions | PASS |
| Select an answer | PASS |
| Check correct answer | PASS |
| Check incorrect answer | PASS |
| Display explanation | PASS |
| Navigate between questions | PASS |
| Calculate final score: 3/5 = 60% | PASS |
| Display answer analysis | PASS |
| Validate empty topic | PASS |
| Handle unavailable backend | PASS |
| Preserve explanation history | PASS |


## Lab 7 — Final validation

Functional testing: 10/10.
Automated unit tests: 31/31.
API control tests: 15/15.

BUG-01 was fixed and retested successfully.

Detailed results: lab7-final-validation.md.
