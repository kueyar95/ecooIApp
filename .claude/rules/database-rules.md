---
paths:
  - "**/prisma/**"
  - "**/database/**"
  - "**/migrations/**"
---
# Reglas de Base de Datos

- **47 tablas** en PostgreSQL 16 + pgvector. Schema completo: `docs/0.1.0/specs/05-database-architecture.md`
- **REGLA ABSOLUTA**: Toda tabla con datos de tenant tiene `org_id` + RLS policy. Sin excepción
- Tablas y columnas en **snake_case** (`core_sections`, `org_id`, `created_at`)
- Migrations versionadas como raw SQL
- RLS policies como raw SQL (no generadas por ORM)
- Prisma client se genera en `apps/api/node_modules/.prisma`
