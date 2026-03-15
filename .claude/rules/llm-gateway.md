---
paths:
  - "apps/api/src/modules/llm/**"
  - "apps/api/src/modules/agents/**"
  - "apps/api/src/modules/assistants/**"
  - "apps/api/src/modules/core/**"
  - "apps/api/src/modules/packs/**"
---
# LLM Gateway — Patrón Obligatorio

NUNCA importar ni usar SDKs de LLM directamente. Siempre vía `LLMGatewayService`.

```typescript
// ✅ CORRECTO
const response = await this.llmGateway.complete({
  operation: 'core-generation',
  model: 'gpt-4o',
  fallback: 'claude-sonnet',
  messages: [...],
  tenantId: orgId,
});

// ❌ INCORRECTO — NUNCA hacer esto
import OpenAI from 'openai';
const openai = new OpenAI();
```

## Modelos por operación
- CORE/Agents: `gpt-4o` → fallback `claude-3.5-sonnet`
- Chat/Assistants: `gpt-4o-mini` → fallback `claude-3.5-haiku`
- Embeddings: `text-embedding-3-small` (sin fallback)
