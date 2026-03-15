#!/bin/bash
# PreToolUse Bash: Valida formato de commit message (conventional commits)
HOOK_DIR="$(cd "$(dirname "$0")" && pwd)"
INPUT=$(cat)
COMMAND=$(echo "$INPUT" | "$HOOK_DIR/json-get.sh" 'tool_input.command')

# Solo interceptar git commit con -m
if [[ ! "$COMMAND" =~ git[[:space:]]+commit.*-m ]]; then
  exit 0
fi

# Extraer el mensaje del commit (heredoc, comillas simples o dobles)
MSG=""
if [[ "$COMMAND" =~ \$\(cat ]]; then
  # Heredoc pattern (prioridad sobre comillas porque lo envuelven)
  MSG=$(echo "$COMMAND" | awk '/<<.*EOF/{found=1;next} found && NF{print;exit}')
elif [[ "$COMMAND" =~ -m[[:space:]]+\"([^\"]+)\" ]]; then
  MSG="${BASH_REMATCH[1]}"
elif [[ "$COMMAND" =~ -m[[:space:]]+\'([^\']+)\' ]]; then
  MSG="${BASH_REMATCH[1]}"
fi

# Si no pudimos extraer el mensaje, dejar pasar (puede ser formato complejo)
if [[ -z "$MSG" ]]; then
  exit 0
fi

# Primera línea del mensaje
FIRST_LINE=$(echo "$MSG" | head -1 | sed 's/^[[:space:]]*//')

# Tipos válidos
VALID_TYPES="feat|fix|refactor|test|chore|docs|style|perf"

# Módulos válidos
VALID_MODULES="auth|core|crm|packs|assistants|agents|tools|workflows|approvals|integrations|files|llm|embeddings|prompts|queue|admin|infra|web|shared"

# Validar formato: type(module): description
if [[ ! "$FIRST_LINE" =~ ^($VALID_TYPES)\(($VALID_MODULES)\):[[:space:]].+ ]]; then
  echo "Formato de commit inválido: '$FIRST_LINE'" >&2
  echo "Formato requerido: type(module): description" >&2
  echo "Tipos: $VALID_TYPES" >&2
  echo "Módulos: $VALID_MODULES" >&2
  exit 2
fi

# Bloquear mensajes genéricos (solo la descripción después de "type(module): ")
DESC=$(echo "$FIRST_LINE" | sed 's/^[^:]*:[[:space:]]*//')
GENERIC_PATTERNS="^(fix|update|changes|wip|tmp|test|asdf|todo|stuff|misc)$"
if [[ "$DESC" =~ $GENERIC_PATTERNS ]]; then
  echo "Mensaje de commit demasiado genérico: '$DESC'. Sé más descriptivo." >&2
  exit 2
fi

exit 0
