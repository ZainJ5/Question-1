# AI-Based Online Examination System

A small Java (Maven) system where many students can submit exams at the same time.
Submissions are checked (student, exam, deadline, duplicates), evaluated asynchronously
and turned into results.

## Modules

| Package | Responsibility |
|---|---|
| `student` | Student data (`Student`, `StudentRegistry`) |
| `exam` | Exams, questions and deadlines (`Exam`, `Question`, `ExamManager`) |
| `submission` | Accepting submissions, stopping duplicates (`SubmissionService`, `SubmissionTracker`) |
| `result` | AI answer evaluation, grades and results (`ResultService`, `GradeCalculator`) |
| `processing` | Concurrency: thread pool, CompletableFuture, producer-consumer queue |

## Build and run

```
mvn clean package
java -jar target/online-examination-system-1.0-SNAPSHOT.jar
```

## CI

GitHub Actions (`.github/workflows/maven-ci.yml`) builds and tests the project on every push.
