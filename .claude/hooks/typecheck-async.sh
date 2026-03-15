#!/bin/bash
# PostToolUse Edit|Write (async): Type-check en background tras edición
HOOK_DIR="$(cd "$(dirname "$0")" && pwd)"
INPUT=$(cat)
FILE_PATH=$(echo "$INPUT" | "$HOOK_DIR/json-get.sh" 'tool_input.file_path')

# Solo type-check archivos TypeScript del API
if [[ ! "$FILE_PATH" =~ \.(ts|tsx)$ ]] || [[ ! "$FILE_PATH" == *"/apps/api/"* ]]; then
  exit 0
fi

cd "$CLAUDE_PROJECT_DIR" 2>/dev/null || exit 0

# Ejecutar tsc --noEmit para el workspace API
OUTPUT=$(npx tsc --noEmit --project apps/api/tsconfig.json 2>&1 | tail -15)
EXIT_CODE=$?

if [ $EXIT_CODE -ne 0 ]; then
  echo "{\"systemMessage\":\"Type errors detectados tras editar $FILE_PATH:\\n$OUTPUT\"}"
else
  echo "{\"suppressOutput\":true}"
fi

exit 0
