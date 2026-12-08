# Current Git branch

## Executive summary

Add a public method to `GitToolBox` that returns the current branch name, without changing commit-message generation.

## Architecture context

Reuse the existing Git process runner, timeout, invocation-directory behavior, and runtime failure handling. `git branch --show-current` reports the short branch name, including for an unborn branch, and produces empty output for detached HEAD. Decode Git output strictly as UTF-8, consistent with staged diff retrieval. Preserve branch-name characters; remove only the command's trailing line terminator. Keep the existing public no-argument construction behavior for the application; provide a package-private directory-based constructor to enable isolated tests without changing the JVM working directory.

The existing uncommitted changes in `src/main/java/org/demo/CommitMsg.java` are unrelated and must not be modified.

## Edge cases handled

- Detached HEAD: return an empty string.
- Newly initialized repository without commits: return its branch name.
- Non-repository directory and other Git failures: propagate the existing runtime failure behavior.
- Nested directory and linked worktree: resolve the branch for the invocation directory.
- Preserve branch names containing slashes and valid non-ASCII characters, including Unicode whitespace; do not strip arbitrary characters.
- Invalid UTF-8 output: fail consistently with staged diff retrieval.
- Repeated calls retrieve the current branch rather than caching it.

## Testing and validation strategy

Add JUnit tests using temporary, isolated Git repositories, a deterministic branch name, and repository-local commit identity. Test normal and unborn branches, branch changes, detached HEAD, non-repository invocation, nested directories, and a linked worktree. Avoid reliance on global Git configuration and do not touch the user's repository. Run the focused tests and full test suite, check the diff, and run the project's formatting check.

Baseline on 2026-12-08: `./mvnw -q spotless:check` fails on pre-existing violations in `GitToolBox.java`, `CommitMessageAiService.java`, and the user-modified `CommitMsg.java`. Format the files changed for this feature only; do not fix unrelated files. Report remaining pre-existing violations rather than treating them as feature regressions.
