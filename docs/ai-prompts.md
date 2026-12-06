# Lab 3 — AI Prompt History

## Prompt 1 — Project analysis

Request:
Analyze the existing StudyAI architecture and identify
the mobile, backend, API and AI components.

Result:
Identified Kotlin, Jetpack Compose, FastAPI and Gemini.
Created the project Knowledge Base.

## Prompt 2 — Planning without context

Request:
Create a plan for implementing three explanation
difficulty levels without project documentation.

Result:
Received a general implementation plan.
Full response: experiments/without-context.md.

## Prompt 3 — Planning with Knowledge Base

Request:
Create the same implementation plan using the
StudyAI Knowledge Base.

Result:
Received a project-specific implementation plan.
Full response: experiments/with-context.md.

## Prompt 4 — Implementation

Request:
Implement difficulty selection in the backend
and Android application.

Result:
Updated main.py and MainActivity.kt.
Added three difficulty levels and API validation.

## Prompt 5 — Debugging

Request:
Resolve the Git error when adding backend/main.py.

Result:
Identified an incorrect relative path.
Used git add main.py from the backend directory.

## Prompt 6 — Testing

Request:
Analyze Swagger and Android testing results.

Result:
15 out of 15 executed manual tests passed.
Other planned scenarios remain Not Run.

## Prompt 7 — Documentation

Request:
Update the Knowledge Base and README according
to the implemented functionality.

Result:
Documented the API contract, architecture,
requirements, decisions, limitations and test results.
