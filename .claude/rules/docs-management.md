---
paths:
  - "docs/**"
  - "CHANGELOG.md"
---
# Gestión de documentación

## Al crear o modificar documentos en docs/
1. Guardar el documento en la carpeta de versión correcta: `docs/{version}/specs/` o `docs/{version}/`
2. Ejecutar `./scripts/update-doc-symlinks.sh` para actualizar `docs/current/`
3. Actualizar `CHANGELOG.md` con una entrada descriptiva del cambio

## Al completar un sprint
1. Crear/actualizar el documento del sprint en `docs/{version}/sprints/sprint-{N}.md`
2. Ejecutar `./scripts/update-doc-symlinks.sh`
3. Agregar entrada en CHANGELOG.md con resumen del sprint completado
4. Si el sprint introduce nuevos specs, crear symlinks en `docs/current/`

## Estructura de versiones
- `docs/0.1.0/` — Fundación (specs base 01-10, sprints S1-S5)
- `docs/0.2.0/` — Deuda técnica + monetización (S6-S9)
- `docs/0.3.0/` — Sofisticación (scoring, módulos, S10-S12)
- `docs/0.4.0/` — en desarrollo
- `docs/current/` — Symlinks a la versión más actual de cada doc

## CHANGELOG.md formato
```markdown
## [version] - YYYY-MM-DD
### Added/Changed/Fixed
- Descripción concisa del cambio
```

## IMPORTANTE
- SIEMPRE referenciar docs desde `docs/current/` (no desde carpetas versionadas)
- Al crear nueva versión (ej: 0.4.0), crear carpeta y ejecutar el script de symlinks
