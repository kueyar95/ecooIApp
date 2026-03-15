#!/bin/bash
# PostToolUse Write: Recuerda actualizar CHANGELOG cuando se escribe en docs/
HOOK_DIR="$(cd "$(dirname "$0")" && pwd)"
INPUT=$(cat)
FILE_PATH=$(echo "$INPUT" | "$HOOK_DIR/json-get.sh" 'tool_input.file_path')

# Solo archivos en docs/ (excluyendo docs/current/ que son symlinks)
if [[ ! "$FILE_PATH" =~ /docs/ ]] || [[ "$FILE_PATH" =~ /docs/current/ ]]; then
  exit 0
fi

# Solo archivos .md nuevos o specs importantes
if [[ ! "$FILE_PATH" =~ \.md$ ]]; then
  exit 0
fi

# Ignorar si es el propio CHANGELOG
if [[ "$FILE_PATH" =~ CHANGELOG\.md$ ]]; then
  exit 0
fi

# Detectar si es un documento de sprint o spec importante
IS_SPRINT=false
IS_SPEC=false

if [[ "$FILE_PATH" =~ sprint ]]; then
  IS_SPRINT=true
fi

if [[ "$FILE_PATH" =~ /specs?/ ]] || [[ "$FILE_PATH" =~ /[0-9]{2}-[a-z] ]]; then
  IS_SPEC=true
fi

if $IS_SPRINT || $IS_SPEC; then
  # Mensaje informativo (no bloquea — exit 0)
  FILENAME=$(basename "$FILE_PATH")
  echo "RECORDATORIO: Se creó/modificó '$FILENAME'." >&2
  echo "Considera actualizar CHANGELOG.md si este cambio es relevante para el historial del proyecto." >&2
fi

exit 0
