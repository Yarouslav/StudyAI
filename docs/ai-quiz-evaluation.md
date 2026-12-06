# AI Quiz Quality Evaluation

## Model

gemini-2.5-flash

## Evaluation criteria

1. Exactly five questions.
2. Four unique answer options.
3. Correct answer identification.
4. Correct explanations.
5. Topic relevance.
6. Difficulty relevance.
7. Ukrainian language quality.

Each criterion is evaluated for five questions.
Maximum score per generated quiz: 35 points.

## Results

| Topic | Difficulty | Score | Quality | Time |
|---|---|---|---|---|
| Python | beginner | 35/35 | 100% | 2.79 s |
| Docker | intermediate | 34/35 | 97.14% | 2.74 s |
| TCP/IP | advanced | 33/35 | 94.29% | 3.81 s |

Total questions evaluated: 15
Total checks: 105
Passed checks: 102
Overall quality score: 97.14%
Average generation time: 3.11 seconds

## Identified limitations

- Docker: awkward wording in question 5.
- TCP/IP: insufficient distinction between flow control
  and congestion control.
- TCP/IP: grammatical error in question 2.
- TCP/IP: inaccurate statement about guaranteed ACK
  delivery in the TIME_WAIT explanation.

## Conclusion

The generated quizzes demonstrated good educational relevance
and correct answer selection among the provided options.

The evaluation is based on a limited sample of three quizzes.
The score is a manual assessment and does not guarantee
the correctness of future AI-generated content.

