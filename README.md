# Expense Ledger

A Kotlin command-line expense tracker for recording personal spending, browsing entries, deleting mistakes, and reviewing monthly totals by category.

## Features

- Add an expense with an ISO date, decimal amount, category, and optional note.
- List all expenses or filter by month.
- Delete an entry by its generated ID.
- Summarize a month by total and category.
- Persist data as JSON using integer minor units and atomic replacement where supported.

## Build and run

The committed Gradle wrapper and pinned dependencies make the build reproducible on a machine with JDK 21.

```text
./gradlew clean build detekt jacocoTestReport
./gradlew run --args="add --date 2026-12-03 --amount 12.50 --category Food --note Lunch"
./gradlew run --args="list --month 2026-12"
./gradlew run --args="summary --month 2026-12"
```

On Windows, use `gradlew.bat` instead of `./gradlew`. Set `EXPENSE_LEDGER_FILE` to choose a different JSON data file.

## Architecture

The domain layer validates `Expense` values and computes monthly summaries. The CLI layer parses subcommands and options, converting invalid input into clear errors. The storage layer exposes `ExpenseRepository` and implements it with a JSON file repository protected by a read/write lock. The application entry point connects these layers and maps user-facing failures to exit codes.

The implementation uses a sorted map for category totals and a linked map for parsed command options. Money is stored as integer minor units to avoid floating-point rounding.

## Verification

The `test` task runs JUnit tests for validation, monthly aggregation, persistence, malformed data, and CLI parsing. `jacocoTestReport` generates HTML and XML coverage reports under `build/reports/jacoco/test/html` and `build/reports/jacoco/test/jacocoTestReport.xml`. Detekt is configured as a build task and must finish without unresolved findings.

## Workflow

The intended branch and pull-request workflow is documented in [docs/branching-model.md](docs/branching-model.md). The report records the actual repository state and distinguishes completed evidence from work that still needs to be performed.

## AI use

OpenAI Codex assisted with design, implementation, tests, build configuration, and documentation. The student remains responsible for reviewing the code, understanding the decisions, running the toolchain, and demonstrating the application. See [docs/AI-USE.md](docs/AI-USE.md).
