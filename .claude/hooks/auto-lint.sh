#!/bin/bash
# PostToolUse Edit|Write (sync): Auto-lint archivos .ts/.tsx tras edición
HOOK_DIR="$(cd "$(dirname "$0")" && pwd)"
INPUT=$(cat)
FILE_PATH=$(echo "$INPUT" | "$HOOK_DIR/json-get.sh" 'tool_input.file_path')

# Solo lint archivos TypeScript
if [[ ! "$FILE_PATH" =~ \.(ts|tsx)$ ]]; then
  exit 0
fi

# Determinar el workspace según el path
if [[ "$FILE_PATH" == *"/apps/api/"* ]]; then
  WORKSPACE="apps/api"
elif [[ "$FILE_PATH" == *"/apps/web/"* ]]; then
  WORKSPACE="apps/web"
else
  exit 0
fi

# Intentar correr eslint --fix (no bloquea si falla)
cd "$CLAUDE_PROJECT_DIR" 2>/dev/null || exit 0
npx eslint --fix "$FILE_PATH" 2>/dev/null

# Si eslint reporta errores no auto-fixeables, informar a Claude
LINT_EXIT=$?
if [ $LINT_EXIT -ne 0 ]; then
  ERRORS=$(npx eslint "$FILE_PATH" --format compact 2>/dev/null | tail -5)
  if [ -n "$ERRORS" ]; then
    echo "{\"decision\":\"block\",\"reason\":\"Lint errors en $FILE_PATH: $ERRORS\"}"
  fi
fi

exit 0
