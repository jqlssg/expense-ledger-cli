# Branching Model

`main` is the integration branch and should contain only buildable, reviewed work. Each change is developed on a short-lived branch named `feature/<short-description>` or `fix/<short-description>`, created from the current `main`.

Changes are proposed through a pull request with a concise purpose, implementation notes, and test evidence. The author checks the diff and resolves review feedback before merging. The required quality check is `./gradlew clean build detekt jacocoTestReport`; feature branches are deleted after merge. Direct pushes to `main` are avoided after the initial repository setup.

This document describes the intended workflow. The report records which repository actions were actually completed for this submission.

