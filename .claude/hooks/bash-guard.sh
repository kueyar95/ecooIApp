#!/bin/bash
# PreToolUse Bash: Bloquea comandos destructivos, push a main, Co-Authored-By
HOOK_DIR="$(cd "$(dirname "$0")" && pwd)"
INPUT=$(cat)
COMMAND=$(echo "$INPUT" | "$HOOK_DIR/json-get.sh" 'tool_input.command')

# 1. Bloquear comandos destructivos
if echo "$COMMAND" | grep -qiE 'rm\s+-rf\s+/|git\s+reset\s+--hard|DROP\s+TABLE|TRUNCATE\s+TABLE|git\s+clean\s+-fd'; then
  echo "Bloqueado: comando destructivo detectado. Pide confirmación explícita al usuario." >&2
  exit 2
fi

# 2. Bloquear push directo a main/master
if echo "$COMMAND" | grep -qE 'git\s+push\s+.*\b(main|master)\b'; then
  echo "Bloqueado: push directo a main/master no permitido. Usa una rama de feature." >&2
  exit 2
fi

# 3. Bloquear force push
if echo "$COMMAND" | grep -qE 'git\s+push\s+.*\s(-f|--force)\b'; then
  echo "Bloqueado: force push no permitido. Pide confirmación al usuario." >&2
  exit 2
fi

# 4. Bloquear Co-Authored-By en commits
if echo "$COMMAND" | grep -qE 'git\s+commit' && echo "$COMMAND" | grep -qi 'Co-Authored-By'; then
  echo "Bloqueado: NUNCA incluir Co-Authored-By en commits de este proyecto." >&2
  exit 2
fi

exit 0
