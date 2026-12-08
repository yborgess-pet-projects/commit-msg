# Task 1: Implement branch retrieval

## Goal

Add a public `String getCurrentBranch()` method to `GitToolBox`.

## Files

- Modify `src/main/java/org/demo/commitmsg/GitToolBox.java` only.

## Technical details and constraints

- Run `git branch --show-current` through the existing `runGit` method and the toolbox's invocation directory, retaining timeout, interruption, process failure, and stderr behavior.
- Strictly decode UTF-8 as in `getStagedDiff()`; extract a private decoding helper if useful while preserving existing staged-diff behavior.
- Remove only the final output line terminator, not arbitrary whitespace. A detached HEAD returns `""`; an unborn branch returns its name. Re-run Git on each invocation.
- For deterministic isolated tests, retain a public no-argument constructor that initializes the current invocation directory, and add a package-private constructor taking a `Path` for the working directory. Normalize the directory consistently with the existing behavior. Preserve compatibility with application construction.
- Do not modify commit-message generation, other source files, or the user's existing changes. Avoid unnecessary comments or new dependencies. Apply project formatting to this file without formatting unrelated files.

## Validation commands

```bash
./mvnw -q -DskipTests compile
git diff --check
```
