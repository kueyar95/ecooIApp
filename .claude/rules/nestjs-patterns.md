---
paths:
  - "apps/api/**/*.ts"
---
# Reglas NestJS

## Arquitectura de módulos
- Un módulo por dominio (controller + service + DTOs)
- Guards para auth/RBAC, Interceptors para logging/tenant, Pipes para validación
- NUNCA lógica de negocio en controllers — solo en services
- PrismaService es global vía DatabaseModule

## TypeScript
- `module: "nodenext"` → imports relativos necesitan extensión `.js`
- Strict mode. No `any` salvo casos justificados con comentario
- Interfaces para DTOs, types para unions/mapped types

## Logging (structured JSON)
- Campos mínimos: `timestamp`, `level`, `service`, `org_id`, `request_id`, `message`
- Agentes: agregar `agent_id`, `execution_id`, `step_number`, `tool_name`

## Error handling
- AllExceptionsFilter global captura todo
- LLM: retry exponential backoff → fallback a otro provider
- Tools de agente: capturar, loggear, retornar como observación de error

## Response envelope
```typescript
{ success: boolean, data: T, meta: { request_id, timestamp } }
```
