#!/bin/bash
# PostToolUse Edit|Write: Valida imports en archivos TypeScript del API
HOOK_DIR="$(cd "$(dirname "$0")" && pwd)"
INPUT=$(cat)
FILE_PATH=$(echo "$INPUT" | "$HOOK_DIR/json-get.sh" 'tool_input.file_path')

# Solo archivos .ts en apps/api/src/
if [[ ! "$FILE_PATH" =~ apps/api/src/.*\.ts$ ]]; then
  exit 0
fi

# Ignorar archivos de test y declaraciones de tipos
if [[ "$FILE_PATH" =~ \.(spec|test|d)\.ts$ ]]; then
  exit 0
fi

# No validar si el archivo no existe (fue borrado)
if [[ ! -f "$FILE_PATH" ]]; then
  exit 0
fi

ERRORS=""

# 1. Verificar imports relativos sin extensión .js (requerido por nodenext)
# Buscar: from './algo' o from '../algo' SIN .js al final
# Excluir: imports de paquetes (no empiezan con .)
BAD_IMPORTS=$(grep -nE "from ['\"]\.\.?/[^'\"]+['\"]" "$FILE_PATH" 2>/dev/null | grep -vE "\.js['\"]" | grep -vE "\.json['\"]" || true)
if [[ -n "$BAD_IMPORTS" ]]; then
  ERRORS="${ERRORS}Imports relativos sin extensión .js (requerido por nodenext):\n${BAD_IMPORTS}\n\n"
fi

# 2. Verificar que no se importen SDKs de LLM directamente
LLM_IMPORTS=$(grep -nE "from ['\"](@anthropic-ai/sdk|openai|@google/generative-ai|@google-ai/generativelanguage)['\"/]" "$FILE_PATH" 2>/dev/null || true)
if [[ -n "$LLM_IMPORTS" ]]; then
  ERRORS="${ERRORS}Import directo de SDK LLM detectado (usar LLMGatewayService):\n${LLM_IMPORTS}\n\n"
fi

if [[ -n "$ERRORS" ]]; then
  echo -e "Problemas de imports en $FILE_PATH:" >&2
  echo -e "$ERRORS" >&2
  echo "Corrige los imports antes de continuar." >&2
  exit 2
fi

exit 0
