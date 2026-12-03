# Expense Ledger

A Kotlin command-line expense tracker for recording personal spending, browsing entries, deleting mistakes, and reviewing monthly totals by category.

The project is prepared with AI assistance. See [AI Use Disclosure](docs/AI-USE.md) for the scope of that assistance and the work that still requires the student's own review and demonstration.

## Project status

The repository is being assembled against the individual-assignment brief. The final README will contain verified build, test, coverage, and analysis results.

## Branching model

See [Branching Model](docs/branching-model.md).

*** Add File: outputs/expense-ledger/docs/branching-model.md
# Branching Model

`main` is the integration branch and should contain only buildable, reviewed work. Each change is developed on a short-lived branch named `feature/<short-description>` or `fix/<short-description>`, created from the current `main`.

Changes are proposed through a pull request with a concise purpose, implementation notes, and test evidence. The author checks the diff and resolves review feedback before merging. The required quality check is `./gradlew clean build detekt jacocoTestReport`; feature branches are deleted after merge. Direct pushes to `main` are avoided after the initial repository setup.

This document describes the intended workflow. The report records which repository actions were actually completed for this submission.

*** Add File: outputs/expense-ledger/docs/AI-USE.md
# AI Use Disclosure

OpenAI Codex was used to help design and generate the initial application source, tests, build configuration, documentation, and report. The student must review the implementation, run it, understand the design choices, and be prepared to explain and modify it during the demonstration. Generated work must not be presented as unaided work.

The repository's commit history records when the generated work was assembled. Pull requests show the change boundaries, but they do not substitute for independent review or the student's own understanding.

