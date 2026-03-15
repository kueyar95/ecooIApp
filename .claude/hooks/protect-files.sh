#!/bin/bash
# PreToolUse Edit|Write: Bloquea edición de archivos críticos
HOOK_DIR="$(cd "$(dirname "$0")" && pwd)"
INPUT=$(cat)
FILE_PATH=$(echo "$INPUT" | "$HOOK_DIR/json-get.sh" 'tool_input.file_path')

PROTECTED=(
  ".env"
  "docker-compose.yml"
  "docker-compose.dev.yml"
  "package-lock.json"
  ".git/"
  "prisma/schema.prisma"
)

for pattern in "${PROTECTED[@]}"; do
  if [[ "$FILE_PATH" == *"$pattern"* ]]; then
    echo "Bloqueado: '$FILE_PATH' es un archivo protegido (patrón: $pattern). Pide confirmación al usuario antes de modificarlo." >&2
    exit 2
  fi
done

exit 0
