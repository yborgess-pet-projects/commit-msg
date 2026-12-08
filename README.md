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

