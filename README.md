# commit-msg

`commit-msg` is a Quarkus command-line tool that asks an OpenAI-compatible AI model to draft a commit message from the current Git index.

## Configuration

By default, the application connects to Ollama running locally at `http://localhost:11434/v1`, using the `qwen3.5:4b` model. Start Ollama and make sure this model is available before running the command. The default API key value (`ollama`) is a placeholder for local Ollama; it is not a hosted-service credential. Override the settings with these environment variables when needed:

| Environment variable | Default | Purpose |
| --- | --- | --- |
| `COMMIT_MSG_APP_MODEL_BASE_URL` | `http://localhost:11434/v1` | OpenAI-compatible API endpoint |
| `COMMIT_MSG_APP_MODEL_NAME` | `qwen3.5:4b` | Model identifier |
| `COMMIT_MSG_APP_MODEL_API_KEY` | `ollama` | API key or compatible placeholder |

For example, to use OpenAI instead:

```sh
COMMIT_MSG_APP_MODEL_BASE_URL=https://api.openai.com/v1/ \
COMMIT_MSG_APP_MODEL_NAME=gpt-6-luna \
COMMIT_MSG_APP_MODEL_API_KEY="${OPENAI_API_KEY}" \
java -jar ./target/quarkus-app/quarkus-run.jar
```

Set `OPENAI_API_KEY` in your environment before running the example.

Git must be installed and available on `PATH`.

## Running

Run the command from a Git working tree that has staged changes:

```sh
./mvnw package
java -jar target/quarkus-app/quarkus-run.jar
```

## Building a native executable

Build the native executable in a Podman container with:

```sh
./mvnw package -Dnative \
  -Dquarkus.native.container-build=true \
  -Dquarkus.native.container-runtime=podman
```

This produces `target/commit-msg-1.0.0-SNAPSHOT-runner`. To install the native application and its OpenAI launcher for your user without root permissions, copy both into `~/.local/bin`:

```sh
mkdir -p "$HOME/.local/bin"
install -m 755 target/commit-msg-1.0.0-SNAPSHOT-runner "$HOME/.local/bin/commit-msg"
install -m 755 commit-msg.sh "$HOME/.local/bin/commit-msg.sh"
```

`~/.local/bin` is a common per-user location for executables, but it may not already be on `PATH`. Add the following line to your shell startup file (such as `~/.profile`) if needed, then open a new shell:

```sh
export PATH="$HOME/.local/bin:$PATH"
```

With `OPENAI_API_KEY` set, run the launcher from a Git working tree with staged changes:

```sh
commit-msg.sh
```

The launcher invokes `~/.local/bin/commit-msg` and forwards any arguments to it.

## Enable automatic commit messages for all repositories commit-msg.sh 

To run the native application automatically when you create a commit, install a Git `prepare-commit-msg` hook in a shared hooks directory. This setup applies to repositories that use your global Git configuration; a repository-specific `core.hooksPath` setting overrides it.

1. Check whether a global hooks directory is already configured:

   ```sh
   HOOKS_DIR=$(git config --global --get core.hooksPath || true)
   if [ -z "$HOOKS_DIR" ]; then
       HOOKS_DIR="$HOME/.config/git/hooks"
   fi
   ```

   Run the following commands in the same shell so they can reuse `HOOKS_DIR`. If a global hooks directory was already configured, inspect its existing hooks before continuing. Setting `core.hooksPath` makes Git use that directory instead of each repository's `.git/hooks` directory. Keep or migrate any hooks you still need, and integrate the steps below if `prepare-commit-msg` already exists.

2. Create the shared hooks directory:

   ```sh
   mkdir -p "$HOOKS_DIR"
   ```

3. Create `"$HOOKS_DIR/prepare-commit-msg"` with this content. If that file already exists, do not overwrite it; add the logic to the existing hook instead.

   ```sh
   cat > "$HOOKS_DIR/prepare-commit-msg" <<'EOF'
   #!/bin/sh

   if [ -n "${2:-}" ]; then
       exit 0
   fi

   if message=$("$HOME/.local/bin/commit-msg.sh"); then
       printf '%s\n' "$message" > "$1"
   else
       echo "Failed to generate a commit message." >&2
       exit 1
   fi
   EOF
   ```

   The hook leaves messages alone when Git supplies a message source, such as `-m`, a template, a merge, or an amended commit. For an ordinary commit, it writes the generated message to Git's message file. If generation fails, the commit is aborted.

4. Make the hook executable and configure Git to use the shared directory:

   ```sh
   chmod +x "$HOOKS_DIR/prepare-commit-msg"
   git config --global core.hooksPath "$HOOKS_DIR"
   ```

5. Test the hook in any repository by staging a change and committing without supplying a message:

   ```sh
   git add path/to/file
   git commit
   ```

   Git opens the editor with the generated message for you to review. `prepare-commit-msg` is not bypassed by `git commit --no-verify`.

To disable the generated-message hook, remove its executable permission:

```sh
chmod -x "$HOOKS_DIR/prepare-commit-msg"
```

If you set `core.hooksPath` only for this setup and want Git to return to each repository's local hooks directory, also run:

```sh
git config --global --unset core.hooksPath
```

## Verification

Tests use isolated Git repositories and a mocked model; they do not require a live model or credentials:

```sh
./mvnw test
./mvnw spotless:check
```

## Debug traces

To debug the request sent to the LLM and its response use the following environment variables:
```sh
QUARKUS_LANGCHAIN4J_LOG_REQUESTS=true
QUARKUS_LANGCHAIN4J_LOG_RESPONSES=true
```

To use Quarkus debug level:
```sh
QUARKUS_LOG_LEVEL=debug
```

