---
paths:
  - "apps/web/**/*.ts"
  - "apps/web/**/*.tsx"
  - "apps/web/**/*.css"
---
# Reglas Frontend (Next.js 16 + React 19)

- Server Components por defecto. `'use client'` solo para interactividad
- Hooks personalizados para lógica reutilizable
- API calls centralizados en `lib/api-client.ts`
- Design system propio — SIN shadcn/ui
- Tailwind CSS 4 utilities, sin clases CSS custom
- Componentes React: PascalCase archivo y export (`CoreEditor.tsx`)
- Hooks: camelCase con prefijo `use` (`useCoreBuilder.ts`)
