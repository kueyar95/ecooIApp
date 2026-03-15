#!/bin/bash
# TaskCompleted: Ejecuta tests antes de marcar tarea como completada
cd "$CLAUDE_PROJECT_DIR" 2>/dev/null || exit 0

# Verificar si hay archivos .ts modificados (skip si solo docs/config)
CHANGED=$(git diff --name-only 2>/dev/null | grep -c '\.ts$' || echo "0")
STAGED=$(git diff --name-only --cached 2>/dev/null | grep -c '\.ts$' || echo "0")

if [ "$CHANGED" -eq 0 ] && [ "$STAGED" -eq 0 ]; then
  exit 0  # Sin cambios de código, skip tests
fi

# Ejecutar tests con --bail (falla rápido)
OUTPUT=$(npm test --workspace=apps/api -- --bail --passWithNoTests 2>&1)
EXIT_CODE=$?

if [ $EXIT_CODE -ne 0 ]; then
  echo "Tests fallando. Corrige los tests antes de completar la tarea:" >&2
  echo "$OUTPUT" | tail -15 >&2
  exit 2
fi

exit 0
