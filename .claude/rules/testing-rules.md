---
paths:
  - "**/*.spec.ts"
  - "**/*.test.ts"
  - "**/test/**"
  - "apps/api/test/**"
---
# Reglas de Testing

- Unit tests para services y utils
- Integration tests para endpoints (Supertest)
- Test de RLS: query sin org_id debe retornar 0 filas
- Jest necesita `moduleNameMapper: { "^(\\.{1,2}/.*)\\.js$": "$1" }` para resolver `.js`
- Mocks vía NestJS DI — NO mockear implementaciones internas
- Nombre: mismo archivo + `.spec.ts` (`core.service.spec.ts`)
