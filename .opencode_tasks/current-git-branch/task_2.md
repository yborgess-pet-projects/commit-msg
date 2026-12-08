# Task 2: Add tests and validate

## Goal

Verify branch retrieval against isolated real Git repositories, without relying on or modifying the user's repository.

## Files

- Create `src/test/java/org/demo/commitmsg/GitToolBoxTest.java`.
- Modify `src/main/java/org/demo/commitmsg/GitToolBox.java` only if a test reveals a defect in task 1.

## Technical details and constraints

- Use the existing test dependency and JUnit Jupiter temporary directories. Initialize repositories with an explicit initial branch and configure commit identity locally; avoid relying on default branch names or global Git configuration.
- Cover a named branch, an unborn branch, switching branches between calls on one toolbox, detached HEAD, invocation outside any repository, invocation from a nested directory, and a linked worktree. Verify a branch name with a slash and valid Unicode, including a Unicode whitespace character, is returned exactly.
- Assert Git setup commands succeed and report diagnostics on failure. Ensure test directories are independent of any parent repository; guard against inherited Git environment variables that redirect the repository or index. Do not rely on a live model or credentials.
- Format only files touched by this feature. Do not modify `CommitMsg.java` or `CommitMessageAiService.java` to fix pre-existing formatting violations. Keep comments minimal.
- Formatting baseline: before this feature, `./mvnw -q spotless:check` fails on the two unrelated files and `GitToolBox.java`; record any remaining violations and ensure feature files have none.

## Validation commands

```bash
./mvnw -q -Dtest=GitToolBoxTest test
./mvnw -q test
./mvnw -q spotless:check
git diff --check
git status --short
```

Report command outcomes and clearly distinguish pre-existing formatting failures from new failures.
