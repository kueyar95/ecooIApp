#!/bin/bash
# SessionStart (compact): Re-inyecta reglas críticas tras compactación de contexto
cat <<'CONTEXT'
RECORDATORIO POST-COMPACTACIÓN — Reglas críticas del proyecto EcooIA:

- IDIOMA: Responder SIEMPRE en español. Código y variables en inglés. Commits en inglés.
- MULTI-TENANCY: Toda tabla con datos de tenant tiene org_id + RLS. Sin excepción.
- LLM GATEWAY: NUNCA llamar SDKs de OpenAI/Anthropic/Google directo. Siempre vía LLMGatewayService.
- TYPESCRIPT: Strict mode. No any. Imports relativos con .js en API (nodenext).
- CONTROLLERS: NUNCA lógica de negocio en controllers — solo en services.
- MODIFICACIONES: NUNCA reescribir archivos completos. Cambios quirúrgicos. Composición > modificación.
- GIT: NUNCA push a main. NUNCA Co-Authored-By. Conventional commits.
- DOCS: Antes de implementar, leer docs/current/ y el CLAUDE.md local del módulo.
- COMMITS: formato 'type(module): description\n\nRefs: US-XXX'. Módulos: auth, core, packs, etc.
CONTEXT
exit 0
