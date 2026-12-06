
import os
import time


from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field, field_validator
from dotenv import load_dotenv
from google import genai

load_dotenv()

API_KEY = os.getenv("GEMINI_API_KEY")
MODEL = os.getenv("GEMINI_MODEL")

app = FastAPI(
    title="StudyAI API",
    version="1.0.0"
)


class ExplainRequest(BaseModel):
    question: str = Field(min_length=1, max_length=2000)

    @field_validator("question")
    @classmethod
    def validate_question(cls, value: str) -> str:
        value = value.strip()

        if not value:
            raise ValueError("Запитання не може бути порожнім")

        return value


class ExplainResponse(BaseModel):
    question: str
    answer: str
    model: str
    response_time: float


@app.get("/")
def root():
    return {"message": "StudyAI Backend is running"}


@app.get("/health")
def health():
    return {"status": "ok"}


@app.post("/explain", response_model=ExplainResponse)
def explain(request: ExplainRequest):

    if not API_KEY or not MODEL:
        raise HTTPException(
            status_code=503,
            detail="AI-сервіс не налаштований"
        )

    start_time = time.perf_counter()

    prompt = f"""
    Ти навчальний AI-помічник StudyAI.

    Поясни запитання українською мовою.

    Вимоги до відповіді:
    1. Дай коротке визначення.
    2. Поясни тему простими словами.
    3. Наведи практичний приклад.
    4. Напиши короткий висновок.
    5. Не вигадуй неперевірені факти.

    Запитання: {request.question}
    """

    try:
        client = genai.Client(api_key=API_KEY)

        response = client.models.generate_content(
            model=MODEL,
            contents=prompt
        )

        answer = response.text

        if not answer or not answer.strip():
            raise HTTPException(
                status_code=502,
                detail="AI не повернув відповідь"
            )

        elapsed_time = round(
            time.perf_counter() - start_time, 2
        )

        return ExplainResponse(
            question=request.question,
            answer=answer,
            model=MODEL,
            response_time=elapsed_time
        )

    except HTTPException:
        raise

    except Exception:
        raise HTTPException(
            status_code=502,
            detail="Помилка AI-сервісу. Спробуйте пізніше."
        )
