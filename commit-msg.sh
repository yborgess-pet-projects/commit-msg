#!/usr/bin/env bash

set -euo pipefail

: "${OPENAI_API_KEY:?Set OPENAI_API_KEY before running this script}"

export COMMIT_MSG_APP_MODEL_BASE_URL="https://api.openai.com/v1/"
export COMMIT_MSG_APP_MODEL_NAME="gpt-6-luna"
export COMMIT_MSG_APP_MODEL_API_KEY="$OPENAI_API_KEY"

exec "$HOME/.local/bin/commit-msg" "$@"
