---
paths:
  - "apps/api/src/modules/**/*.ts"
  - "apps/api/src/common/**/*.ts"
---
# Multi-Tenancy — Patrón Obligatorio

Shared Schema + Row Level Security (RLS). Cada request lleva `org_id` desde JWT.

```typescript
// TenantGuard inyecta org_id en contexto PostgreSQL
await this.dataSource.query(`SET LOCAL app.current_org_id = '${orgId}'`);

// RLS Policy (en CADA tabla con org_id):
// CREATE POLICY tenant_isolation ON tabla
//   USING (org_id = current_setting('app.current_org_id')::uuid);
```

- TODA tabla con datos de tenant DEBE tener `org_id` + RLS
- TenantInterceptor extrae org_id del JWT y lo setea en contexto
- NUNCA queries sin filtro de org_id en datos multi-tenant
