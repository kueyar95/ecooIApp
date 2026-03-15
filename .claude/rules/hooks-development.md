---
paths:
  - ".claude/hooks/**"
  - ".claude/settings.json"
---

# Desarrollo de Hooks — Reglas

## Estructura de un hook

```bash
#!/bin/bash
# {EventName} [{Matcher}]: Descripción corta
HOOK_DIR="$(cd "$(dirname "$0")" && pwd)"
INPUT=$(cat)
FIELD=$(echo "$INPUT" | "$HOOK_DIR/json-get.sh" 'tool_input.field_name')

# Lógica del hook...

exit 0  # 0=permitir, 2=bloquear
```

## Exit codes
- `0` → Permitir la acción (o hook informativo completado)
- `2` → Bloquear la acción. Mensaje en stderr se muestra al agente

## I/O
- **stdin**: JSON con `tool_name` y `tool_input` (PreToolUse/PostToolUse) o contexto del evento
- **stdout**: Opcional. JSON estructurado para hooks que devuelven datos (ej: SubagentStart con `hookSpecificOutput`)
- **stderr**: Mensajes informativos o de error que el agente ve

## Utilidades disponibles
- `$HOOK_DIR/json-get.sh 'path.to.field'` — Extrae campo de JSON en stdin (usa node, no jq)
- `$CLAUDE_PROJECT_DIR` — Raíz del proyecto

## Convenciones del proyecto
- Timeout: 5s para validaciones simples, 30s para lint, 120s para tests
- `async: true` solo para operaciones lentas que no bloquean (typecheck, lint pesado)
- Hooks bloqueantes (exit 2) SIEMPRE explican el motivo en stderr
- Hooks informativos (exit 0 con mensaje) usan stderr para el mensaje
- NO usar jq (no instalado) — usar json-get.sh o node inline
- Matchers: regex que matchea tool_name (ej: `Edit|Write`, `Bash`, vacío = todos)

## Eventos disponibles
| Evento | Cuándo se ejecuta | Input |
|--------|-------------------|-------|
| PreToolUse | Antes de ejecutar una herramienta | tool_name, tool_input |
| PostToolUse | Después de ejecutar una herramienta | tool_name, tool_input, tool_result |
| TaskCompleted | Cuando el agente marca una tarea como completa | Contexto de la tarea |
| SessionStart | Al iniciar sesión (matcher: `compact` para post-compactación) | Contexto de sesión |
| SubagentStart | Al crear un subagente | Contexto del subagente |
| Notification | Cuando el agente necesita atención del usuario | Notificación |

## Registro en settings.json
```json
{
  "hooks": {
    "EventName": [
      {
        "matcher": "regex_pattern",
        "hooks": [
          {
            "type": "command",
            "command": "$CLAUDE_PROJECT_DIR/.claude/hooks/script.sh",
            "timeout": 5
          }
        ]
      }
    ]
  }
}
```
