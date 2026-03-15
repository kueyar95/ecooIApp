#!/bin/bash
# SubagentStart: Inyecta contexto del proyecto en cada subagent
echo '{
  "hookSpecificOutput": {
    "hookEventName": "SubagentStart",
    "additionalContext": "Proyecto EcooIA — Reglas clave:\n- Responder en español. Código en inglés.\n- NestJS + Prisma + PostgreSQL (pgvector) + Redis + BullMQ.\n- Multi-tenancy con RLS (org_id en cada tabla).\n- LLM Gateway: nunca SDKs directos, siempre LLMGatewayService.\n- TypeScript strict, no any, imports con .js (nodenext en API).\n- Conventional commits en inglés. NUNCA Co-Authored-By.\n- Docs de referencia en docs/current/. CLAUDE.md locales por módulo."
  }
}'
exit 0
