# Lab 7 — Final Integration and Validation

## Project

StudyAI is an Android AI-powered educational application.

Technology stack:
- Kotlin and Jetpack Compose
- MVVM and Dependency Injection
- Room / SQLite
- Python and FastAPI
- Google Gemini 2.5 Flash

## Final user scenario

The user enters an educational question, selects a difficulty
level and receives an AI-generated explanation.
The result is saved in local history.

The user can also generate a quiz, answer five questions
and receive a score with explanations.

## Acceptance criteria

1. Valid questions generate educational explanations.
2. Empty input is rejected.
3. Successful explanations are saved in local history.
4. API failures are handled without application crashes.
5. Quiz generation and score calculation work correctly.

## Functional testing

| ID | Scenario | Result |
|---|---|---|
| FT-01 | Explanation generation and history | PASS |
| FT-02 | Empty question | PASS |
| FT-03 | Network unavailable | PASS |
| FT-04 | Backend unavailable | PASS |
| FT-05 | Rapid repeated clicks | PASS after fix |
| FT-06 | Application background mode | PASS |
| FT-07 | AI quiz and score calculation | PASS |
| FT-08 | Simulated AI service failure | PASS |
| FT-09 | Recovery after failure | PASS |
| FT-10 | APK installation | PASS |

FT-08 used a temporary mock server returning HTTP 502.
Some manual results were confirmed by the tester.

## Automated testing

- Total tests: 31
- Failed tests: 0
- Successful tests: 31

## Fixed defect

ID: BUG-01

Problem:
Repeated clicks could produce duplicate requests.

Solution:
- Atomic state transition using compareAndSet.
- A 1000 ms rapid-click protection interval.
- Existing loading-state protection retained.

Retest: PASS, confirmed by the tester.

The exact original cause was not independently isolated.

## AI evaluation

Model: gemini-2.5-flash

Control dataset:
- 6 typical quiz requests
- 2 boundary quiz requests
- 2 invalid quiz requests
- 5 explanation regression requests

Results:
- API checks: 15/15
- Successful generation requests: 13/13
- Invalid requests rejected: 2/2
- Quiz questions generated: 40
- Educational explanations generated: 5

Manual quiz quality assessment: 95%.

The quality score is a rubric-based assessment,
not a general accuracy guarantee.

Raw results: lab7_ai_results.json

## Build and deployment

Debug APK build: successful.
APK installation on Android emulator: successful.

Environment:
- Windows 11
- Android Studio
- Pixel 6 emulator
- Android API 35
- Local FastAPI backend

## Known limitations

- AI responses may contain factual inaccuracies.
- Internet and backend availability are required.
- Gemini API quotas may affect availability.
- Local history is stored on the device.
- AI quality evaluation uses a limited dataset.
- Production deployment is outside the project scope.

## AI coding assistant contribution

ChatGPT assisted with implementation planning,
code changes, debugging, test design and documentation.

The developer executed commands, built the application,
performed manual checks and verified test results.
