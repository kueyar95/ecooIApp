#!/bin/bash
# Notification: Alerta cuando Claude necesita input (WSL2 compatible)

# Intentar notify-send (Linux nativo)
if command -v notify-send &>/dev/null; then
  notify-send "Claude Code" "Claude necesita tu atención" 2>/dev/null
# Intentar PowerShell toast (WSL2)
elif command -v powershell.exe &>/dev/null; then
  powershell.exe -Command "[console]::beep(800,300)" 2>/dev/null
# Fallback: terminal bell
else
  echo -e '\a'
fi

exit 0
