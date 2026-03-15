#!/bin/bash
# PreToolUse Bash: Valida formato de nombre de rama
HOOK_DIR="$(cd "$(dirname "$0")" && pwd)"
INPUT=$(cat)
COMMAND=$(echo "$INPUT" | "$HOOK_DIR/json-get.sh" 'tool_input.command')

# Detectar creación de rama: git checkout -b o git switch -c
BRANCH_NAME=""
if [[ "$COMMAND" =~ git[[:space:]]+checkout[[:space:]]+-b[[:space:]]+([a-zA-Z0-9/_-]+) ]]; then
  BRANCH_NAME="${BASH_REMATCH[1]}"
elif [[ "$COMMAND" =~ git[[:space:]]+switch[[:space:]]+-c[[:space:]]+([a-zA-Z0-9/_-]+) ]]; then
  BRANCH_NAME="${BASH_REMATCH[1]}"
fi

# Si no es creación de rama, dejar pasar
if [[ -z "$BRANCH_NAME" ]]; then
  exit 0
fi

# Patrones válidos de rama
# feature/S{n}-US{nnn}-descripcion o feature/S{n}-descripcion
# fix/S{n}-US{nnn}-descripcion o fix/S{n}-descripcion
# hotfix/descripcion
# chore/descripcion
# refactor/descripcion
# docs/descripcion
VALID_PATTERN="^(feature|fix)/S[0-9]+-[a-z0-9-]+$|^(hotfix|chore|refactor|docs)/[a-z0-9-]+$"

if [[ ! "$BRANCH_NAME" =~ $VALID_PATTERN ]]; then
  echo "Nombre de rama inválido: '$BRANCH_NAME'" >&2
  echo "Formatos válidos:" >&2
  echo "  feature/S{n}-{descripcion}     (ej: feature/S2-core-builder-api)" >&2
  echo "  fix/S{n}-{descripcion}         (ej: fix/S1-rls-policy-missing)" >&2
  echo "  hotfix/{descripcion}           (ej: hotfix/critical-auth-bug)" >&2
  echo "  chore/{descripcion}            (ej: chore/update-dependencies)" >&2
  echo "  refactor/{descripcion}         (ej: refactor/llm-gateway)" >&2
  echo "  docs/{descripcion}             (ej: docs/api-specification)" >&2
  exit 2
fi

# Bloquear nombres genéricos
GENERIC_NAMES="^(feature|fix|chore|hotfix|refactor|docs)/(test|tmp|wip|temp|asdf|branch|new|dev)$"
if [[ "$BRANCH_NAME" =~ $GENERIC_NAMES ]]; then
  echo "Nombre de rama demasiado genérico: '$BRANCH_NAME'. Sé más descriptivo." >&2
  exit 2
fi

exit 0
